package com.t29;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.t29.common.BusinessException;
import com.t29.dto.Requests.*;
import com.t29.mapper.UserMapper;
import com.t29.security.CurrentUser;
import com.t29.service.LectureService;
import com.t29.service.StatusLogService;
import com.t29.vo.LectureVO;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** Runs against a separately initialized MySQL 8 test database. No in-memory substitute. */
@SpringBootTest
@AutoConfigureMockMvc(print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named = "T29_INTEGRATION_TEST", matches = "true")
class MySqlIntegrationTest {
  @Autowired LectureService lectures;
  @Autowired UserMapper users;
  @Autowired JdbcTemplate jdbc;
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @MockBean Clock clock;
  @SpyBean StatusLogService logs;
  final List<Long> created = new ArrayList<>();
  final ZoneId zone = ZoneId.of("Asia/Shanghai");

  @BeforeEach
  void setup() {
    now("2035-01-01T09:00:00");
    CurrentUser.set(users.selectById(2L));
  }

  @AfterEach
  void cleanup() {
    reset(logs);
    for (Long id : created) {
      jdbc.update("DELETE FROM business_status_log WHERE lecture_id=?", id);
      jdbc.update("DELETE p FROM participation_process_record p JOIN lecture_registration r"
          + " ON r.id=p.registration_id WHERE r.lecture_id=?", id);
      jdbc.update("DELETE c FROM lecture_checkin c JOIN lecture_registration r"
          + " ON r.id=c.registration_id WHERE r.lecture_id=?", id);
      jdbc.update("DELETE FROM lecture_registration WHERE lecture_id=?", id);
      jdbc.update("DELETE FROM lecture WHERE id=?", id);
    }
    CurrentUser.clear();
  }

  void now(String local) {
    when(clock.getZone()).thenReturn(zone);
    when(clock.instant()).thenReturn(LocalDateTime.parse(local).atZone(zone).toInstant());
  }

  LectureVO draft() {
    var v =
        lectures.create(
            new LectureInput(
                "集成测试讲座",
                "独立测试数据库中的事务与权限用例",
                "模拟讲者",
                "科技前沿",
                10L,
                20,
                LocalDateTime.parse("2035-01-01T10:00:00"),
                LocalDateTime.parse("2035-01-01T10:10:00"),
                LocalDateTime.parse("2035-01-01T10:20:00"),
                LocalDateTime.parse("2035-01-01T11:00:00"),
                LocalDateTime.parse("2035-01-01T12:00:00"),
                null,
                "auto"));
    created.add(v.getId());
    return v;
  }

  LectureVO move(LectureVO v, String action) {
    return lectures.transition(v.getId(), new Transition(action, v.getVersion(), "自动化验证"));
  }

  @Test
  void coverDateFilterAndActorIdentityAreReturnedFromDatabase() {
    LectureVO v = draft();
    assertEquals("auto", lectures.detail(v.getId()).getCoverKey());
    jdbc.update("UPDATE lecture SET cover_key='notebook' WHERE id=?", v.getId());
    assertEquals("notebook", lectures.detail(v.getId()).getCoverKey());
    assertTrue(
        lectures.list(1, 100, null, null, null, LocalDate.of(2035, 1, 1)).records().stream()
            .anyMatch(x -> x.getId().equals(v.getId())));
    assertTrue(
        lectures.list(1, 100, null, null, null, LocalDate.of(2035, 1, 2)).records().stream()
            .noneMatch(x -> x.getId().equals(v.getId())));
    var record = lectures.logs(v.getId()).getFirst();
    assertEquals(2L, record.actorId());
    assertEquals(users.selectById(2L).getDisplayName(), record.actorName());
    assertEquals("ORGANIZER", record.actorRole());
    var rejected =
        assertThrows(
            org.springframework.dao.DataAccessException.class,
            () -> jdbc.update("UPDATE lecture SET cover_key='unknown' WHERE id=?", v.getId()));
    assertEquals(3819, ((java.sql.SQLException) rejected.getRootCause()).getErrorCode());
    assertEquals("notebook", lectures.detail(v.getId()).getCoverKey());
  }

  String token(String username) throws Exception {
    var r =
        mvc.perform(
                post("/api/auth/login")
                    .contentType("application/json")
                    .content(
                        json.writeValueAsString(
                            Map.of("username", username, "password", "T29Demo!2026"))))
            .andExpect(status().isOk())
            .andReturn();
    return "Bearer "
        + json.readTree(r.getResponse().getContentAsString()).path("data").path("token").asText();
  }

  @Test
  void subsecondLectureScheduleCannotCollapseWhenSavedToMysql() {
    var t = LocalDateTime.of(2035, 1, 2, 10, 0);
    var input = new LectureInput("时间精度测试", "模拟讲座", "模拟讲者", "人文艺术", 10L, 20,
        t, t, t.plusNanos(1), t.plusHours(1), t.plusDays(1), null, "auto");
    var error = assertThrows(BusinessException.class, () -> lectures.create(input));
    assertEquals(400, error.getStatus());
  }

  @Test
  @org.springframework.transaction.annotation.Transactional
  void fractionalCapacityCannotBeSilentlyRoundedDown() throws Exception {
    mvc.perform(post("/api/venues").header("Authorization", token("admin_demo"))
            .contentType("application/json").content("""
                {"name":"小数容量测试","location":"模拟校区","capacity":12.9,"enabled":1}
                """))
        .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40000));
    assertEquals(0, jdbc.queryForObject(
        "SELECT COUNT(*) FROM venue WHERE name='小数容量测试'", Integer.class));
  }

  @Test
  void sixStagesWriteSixLogs() {
    var v = move(draft(), "PUBLISH");
    now("2035-01-01T10:10:00");
    v = move(v, "OPEN_CHECKIN");
    now("2035-01-01T10:20:00");
    v = move(v, "START");
    now("2035-01-01T11:00:00");
    v = move(v, "FINISH");
    now("2035-01-01T12:00:00");
    v = move(v, "CLOSE");
    assertEquals("CLOSED", v.getStatus());
    assertEquals(
        6,
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM business_status_log WHERE lecture_id=?",
            Integer.class,
            v.getId()));
  }

  @Test
  void logFailureRollsBackLectureUpdate() {
    var v = draft();
    doThrow(new IllegalStateException("test-only log failure"))
        .when(
            org.springframework.test.util.AopTestUtils.<StatusLogService>getUltimateTargetObject(
                logs))
        .append(eq(v.getId()), isNull(), eq("LECTURE"), eq("DRAFT"), eq("REG_OPEN"), anyString());
    assertThrows(IllegalStateException.class, () -> move(v, "PUBLISH"));
    assertEquals(
        "DRAFT",
        jdbc.queryForObject("SELECT status FROM lecture WHERE id=?", String.class, v.getId()));
    assertEquals(
        0, jdbc.queryForObject("SELECT version FROM lecture WHERE id=?", Integer.class, v.getId()));
    assertEquals(
        1,
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM business_status_log WHERE lecture_id=?",
            Integer.class,
            v.getId()));
  }

  @Test
  void staleVersionDoesNotDuplicateLog() {
    var v = draft();
    move(v, "PUBLISH");
    assertThrows(BusinessException.class, () -> move(v, "PUBLISH"));
    assertEquals(2, lectures.logs(v.getId()).size());
  }

  @Test
  void earlyCheckinIsRefused() {
    var v = move(draft(), "PUBLISH");
    assertThrows(BusinessException.class, () -> move(v, "OPEN_CHECKIN"));
    assertEquals("REG_OPEN", lectures.detail(v.getId()).getStatus());
  }

  @Test
  void illegalJumpIsRefused() {
    var v = draft();
    assertThrows(BusinessException.class, () -> move(v, "FINISH"));
  }

  @Test
  void cancellationWritesTrace() {
    var v = move(draft(), "CANCEL");
    assertEquals("CANCELLED", v.getStatus());
    assertEquals(2, lectures.logs(v.getId()).size());
  }

  @Test
  void conflictingVenueCannotBePublished() {
    move(draft(), "PUBLISH");
    var other = draft();
    assertThrows(BusinessException.class, () -> move(other, "PUBLISH"));
    assertEquals("DRAFT", lectures.detail(other.getId()).getStatus());
  }

  @Test
  void cancellingLectureAlsoCancelsItsActiveRegistration() {
    var v = move(draft(), "PUBLISH");
    jdbc.update(
        "INSERT INTO"
            + " lecture_registration(lecture_id,student_id,status,eligible_at_cutoff,version,created_at)"
            + " VALUES (?,4,'REGISTERED',0,0,NOW())",
        v.getId());
    assertEquals("CANCELLED", move(v, "CANCEL").getStatus());
    assertEquals("CANCELLED", jdbc.queryForObject(
        "SELECT status FROM lecture_registration WHERE lecture_id=?", String.class, v.getId()));
    assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM business_status_log WHERE"
        + " lecture_id=? AND registration_id IS NOT NULL AND to_status='CANCELLED'", Integer.class, v.getId()));
  }

  @Test
  void cancelledStudentCanRegisterAgainAndAnotherStudentCannotReadTheirHistory() throws Exception {
    var v = move(draft(), "PUBLISH");
    String a = token("student_01"), b = token("student_02");
    String register = "/api/lectures/" + v.getId() + "/registrations";
    var response = mvc.perform(post(register).header("Authorization", a))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("REGISTERED")).andReturn();
    long id = json.readTree(response.getResponse().getContentAsString()).at("/data/id").asLong();
    String detail = "/api/registrations/" + id;
    mvc.perform(post(register).header("Authorization", a)).andExpect(status().isConflict());
    mvc.perform(get(detail).header("Authorization", b)).andExpect(status().isForbidden());
    mvc.perform(get(detail + "/process-records").header("Authorization", b)).andExpect(status().isForbidden());
    mvc.perform(post("/api/registrations/my/" + id + "/cancel").header("Authorization", b))
        .andExpect(status().isForbidden());
    mvc.perform(post(detail + "/cancellations").header("Authorization", a))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("CANCELLED"));
    mvc.perform(post(detail + "/cancellations").header("Authorization", a)).andExpect(status().isConflict());
    mvc.perform(post(register).header("Authorization", a))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value((int) id));
    mvc.perform(get(detail + "/process-records").header("Authorization", a))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(3));
    mvc.perform(get("/api/me/registrations").param("lectureId", Long.toString(v.getId())).header("Authorization", a))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1));
    now("2035-01-01T10:00:00");
    mvc.perform(post(detail + "/cancellations").header("Authorization", a)).andExpect(status().isConflict());
    mvc.perform(post(register).header("Authorization", b)).andExpect(status().isConflict());
  }

  @Test
  void personalOverviewUsesAllRecordsAndReturnsTheNextUpcomingLecture() throws Exception {
    var v = move(draft(), "PUBLISH");
    String student = token("student_01");
    mvc.perform(post("/api/lectures/" + v.getId() + "/registrations").header("Authorization", student))
        .andExpect(status().isOk());
    int total = jdbc.queryForObject("SELECT COUNT(*) FROM lecture_registration WHERE student_id=4", Integer.class);
    mvc.perform(get("/api/me/registrations?size=1").header("Authorization", student))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.records.length()").value(1));
    mvc.perform(get("/api/me/registrations/overview").header("Authorization", student))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(total))
        .andExpect(jsonPath("$.data.next.lectureId").value(v.getId().intValue()));
    mvc.perform(get("/api/me/registrations/overview").header("Authorization", token("organizer_demo")))
        .andExpect(status().isForbidden());
  }

  @Test
  void twoStudentsCompetingForLastSeatCannotExceedCapacity() throws Exception {
    var v = draft();
    jdbc.update("UPDATE lecture SET capacity=1 WHERE id=?", v.getId());
    move(v, "PUBLISH");
    var a = token("student_01");
    var b = token("student_02");
    var begin = new CountDownLatch(1);
    try (var pool = Executors.newFixedThreadPool(2)) {
      List<Future<Integer>> results = new ArrayList<>();
      for (var auth : List.of(a, b)) {
        results.add(pool.submit(() -> {
          begin.await();
          return mvc.perform(post("/api/lectures/" + v.getId() + "/registrations")
              .header("Authorization", auth)).andReturn().getResponse().getStatus();
        }));
      }
      begin.countDown();
      assertEquals(Set.of(200, 409), new HashSet<>(List.of(
          results.get(0).get(10, TimeUnit.SECONDS), results.get(1).get(10, TimeUnit.SECONDS))));
    }
    assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM lecture_registration WHERE lecture_id=?",
        Integer.class, v.getId()));
  }

  @Test
  void startFixesCutoffRosterAndRollsBackEveryParticipantIfALogFails() throws Exception {
    var v = move(draft(), "PUBLISH");
    String a = token("student_01"), b = token("student_02"), owner = token("organizer_demo");
    String lecture = "/api/lectures/" + v.getId();
    for (String auth : List.of(a, b)) {
      mvc.perform(post(lecture + "/registrations").header("Authorization", auth)).andExpect(status().isOk());
    }
    mvc.perform(post(lecture + "/checkins").header("Authorization", a)).andExpect(status().isConflict());
    now("2035-01-01T10:10:00");
    CurrentUser.set(users.selectById(2L));
    var open = move(v, "OPEN_CHECKIN");
    mvc.perform(post(lecture + "/checkins").header("Authorization", a)).andExpect(status().isOk())
        .andExpect(jsonPath("$.data.checkedAt").isNotEmpty());
    mvc.perform(post(lecture + "/checkins").header("Authorization", a)).andExpect(status().isConflict());
    now("2035-01-01T10:20:00");
    mvc.perform(post(lecture + "/checkins").header("Authorization", b)).andExpect(status().isConflict());
    CurrentUser.set(users.selectById(2L));
    var logger = org.springframework.test.util.AopTestUtils.<StatusLogService>getUltimateTargetObject(logs);
    doThrow(new IllegalStateException("模拟缺席日志失败")).when(logger).append(eq(v.getId()), anyLong(),
        eq("REGISTRATION"), eq("REGISTERED"), eq("NO_SHOW"), anyString());
    assertThrows(IllegalStateException.class, () -> move(open, "START"));
    assertEquals("CHECKIN_OPEN", lectures.detail(v.getId()).getStatus());
    assertEquals(List.of("CHECKED_IN", "REGISTERED"), jdbc.queryForList(
        "SELECT status FROM lecture_registration WHERE lecture_id=? ORDER BY id", String.class, v.getId()));
    assertEquals(3, jdbc.queryForObject("SELECT COUNT(*) FROM participation_process_record p JOIN"
        + " lecture_registration r ON r.id=p.registration_id WHERE r.lecture_id=?", Integer.class, v.getId()));
    reset(logger);
    move(open, "START");
    assertEquals(2, jdbc.queryForObject("SELECT SUM(eligible_at_cutoff) FROM lecture_registration WHERE lecture_id=?",
        Integer.class, v.getId()));
    mvc.perform(get(lecture + "/checkins").header("Authorization", owner))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.records[0].status").value("ATTENDED"));
    mvc.perform(get(lecture + "/absences").header("Authorization", owner))
        .andExpect(status().isOk()).andExpect(jsonPath("$.data.records[0].status").value("NO_SHOW"));
    mvc.perform(get(lecture + "/registrations").header("Authorization", token("organizer_b")))
        .andExpect(status().isForbidden());
  }

  @Test
  void parallelPublicationOnlySucceedsOnce() throws Exception {
    var v = draft();
    var begin = new CountDownLatch(1);
    try (var pool = Executors.newFixedThreadPool(2)) {
      Callable<Boolean> call =
          () -> {
            CurrentUser.set(users.selectById(2L));
            try {
              begin.await();
              move(v, "PUBLISH");
              return true;
            } catch (BusinessException e) {
              return false;
            } finally {
              CurrentUser.clear();
            }
          };
      var a = pool.submit(call);
      var b = pool.submit(call);
      begin.countDown();
      assertNotEquals(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
    }
    assertEquals(2, lectures.logs(v.getId()).size());
  }

  @Test
  void differentOrganizersCannotAccessEachOther() throws Exception {
    var v = draft();
    mvc.perform(get("/api/lectures/" + v.getId()).header("Authorization", token("organizer_b")))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value(40300));
  }

  @Test
  void studentCannotCreateLectureOrListUsers() throws Exception {
    String t = token("student_01");
    mvc.perform(get("/api/users").header("Authorization", t)).andExpect(status().isForbidden());
    mvc.perform(get("/api/lectures/overview").header("Authorization", t))
        .andExpect(status().isForbidden());
  }

  @Test
  void studentCannotReadDraftOrStatusLog() throws Exception {
    var v = draft();
    String t = token("student_01");
    mvc.perform(get("/api/lectures/" + v.getId()).header("Authorization", t))
        .andExpect(status().isNotFound());
    mvc.perform(get("/api/lectures/" + v.getId() + "/status-logs").header("Authorization", t))
        .andExpect(status().isForbidden());
  }

  @Test
  void unauthenticatedRequestFailsAndHealthIsPublic() throws Exception {
    mvc.perform(get("/api/lectures")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/health")).andExpect(status().isOk());
  }

  @Test
  void queryValidationRejectsInvalidPageSize() throws Exception {
    mvc.perform(get("/api/lectures?size=101").header("Authorization", token("organizer_demo")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void joinAndFilteredPaginationReturnOnlyOwnedRows() throws Exception {
    mvc.perform(
            get("/api/lectures?status=REG_OPEN&size=1")
                .header("Authorization", token("organizer_demo")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.records[0].organizerId").value(2))
        .andExpect(jsonPath("$.data.records[0].venueName").isNotEmpty())
        .andExpect(jsonPath("$.data.records[0].status").value("REG_OPEN"));
  }

  @Test
  void registrationCannotSupplyPrivilegedRole() throws Exception {
    mvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(
                    "{\"username\":\"test_elevated\",\"password\":\"T29Demo!2026\",\"displayName\":\"模拟\",\"role\":\"ADMIN\"}"))
        .andExpect(status().isBadRequest());
    assertEquals(
        0,
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM sys_user WHERE username='test_elevated'", Integer.class));
  }
}
