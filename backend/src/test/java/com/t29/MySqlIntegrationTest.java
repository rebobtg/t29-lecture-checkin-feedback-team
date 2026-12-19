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

/** 仅在单独初始化的 MySQL 8 教学测试库运行。失败时禁止打印请求头和登录响应。 */
@SpringBootTest
@AutoConfigureMockMvc(print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named = "T29_INTEGRATION_TEST", matches = "true")
class MySqlIntegrationTest {
  @Autowired LectureService lectures;
  @Autowired com.t29.feedback.service.FeedbackService feedback;
  @Autowired com.t29.feedback.service.StatService statistics;
  @Autowired com.t29.registration.ParticipationService participation;
  @Autowired org.springframework.transaction.support.TransactionTemplate transaction;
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
  @org.junit.jupiter.api.extension.ExtendWith(org.springframework.boot.test.system.OutputCaptureExtension.class)
  void registrationLogOnlyAppearsAfterCommit(org.springframework.boot.test.system.CapturedOutput output) {
    var lecture = move(draft(), "PUBLISH");
    CurrentUser.set(users.selectById(4L));
    // 用真实的外层事务回滚一次，再验证同一学生可以重新报名且仅打印已提交的编号。
    transaction.executeWithoutResult(status -> {
      var row = participation.register(lecture.getId());
      assertFalse(output.getAll().contains("registrationId=" + row.getId() + " "));
      status.setRollbackOnly();
    });
    var saved = participation.register(lecture.getId());
    assertTrue(output.getAll().contains("registrationId=" + saved.getId() + " "));
  }

  @Test
  void reRegistrationUsesLatestEffectiveDateButRetainsOriginalTrace() {
    now("2034-12-30T08:00:00");
    var lecture = move(draft(), "PUBLISH");
    CurrentUser.set(users.selectById(4L));
    var first = participation.register(lecture.getId());
    participation.cancel(first.getId());
    now("2034-12-31T10:15:00");
    var last = participation.register(lecture.getId());
    assertEquals(first.getId(), last.getId());
    assertEquals(LocalDateTime.parse("2034-12-31T10:15:00"), last.getCreatedAt());
    var history = participation.history(last.getId());
    assertEquals(first.getCreatedAt(), history.getFirst().createdAt());
    assertEquals(last.getCreatedAt(), history.getLast().createdAt());
    CurrentUser.set(users.selectById(1L));
    var days = statistics.trend(LocalDate.of(2034, 12, 30), LocalDate.of(2034, 12, 31), "day");
    assertEquals(1, days.size());
    assertEquals("2034-12-31", days.getFirst().getDate());
    assertEquals(1, days.getFirst().getRegistrationCount());
  }

  @Test
  void lastFractionOfCheckinWindowMustNotRoundIntoStartTime() {
    var lecture = move(draft(), "PUBLISH");
    CurrentUser.set(users.selectById(4L));
    var row = participation.register(lecture.getId());
    CurrentUser.set(users.selectById(2L));
    now("2035-01-01T10:10:00");
    move(lecture, "OPEN_CHECKIN");
    CurrentUser.set(users.selectById(4L));
    now("2035-01-01T10:19:59.999999");
    var checked = participation.checkinForRegistration(row.getId());
    assertTrue(checked.getCheckedAt().isBefore(lecture.getStartAt()), checked.getCheckedAt().toString());
    assertEquals(checked.getCheckedAt(), participation.history(row.getId()).getLast().createdAt());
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
  void registrationCannotLeakForeignDraftThroughConflictMessage() {
    var lecture = draft();
    CurrentUser.set(users.selectById(4L));
    var error = assertThrows(BusinessException.class, () -> participation.register(lecture.getId()));
    assertEquals(404, error.getStatus());
    var checkin = assertThrows(BusinessException.class,
        () -> participation.checkinForLecture(lecture.getId()));
    assertEquals(404, checkin.getStatus());
    var rating = new com.t29.feedback.dto.FeedbackCreateDTO();
    rating.setLectureId(lecture.getId());
    var review = assertThrows(BusinessException.class, () -> feedback.create(rating));
    assertEquals(404, review.getStatus());
  }

  @Test
  void simultaneousCheckinsViaBothEndpointsLeaveOneReceiptAndOneTrace() throws Exception {
    var lecture = move(draft(), "PUBLISH");
    CurrentUser.set(users.selectById(4L));
    long id = participation.register(lecture.getId()).getId();
    CurrentUser.set(users.selectById(2L));
    now("2035-01-01T10:10:00");
    move(lecture, "OPEN_CHECKIN");
    String bearer = token("student_01");
    var barrier = new CyclicBarrier(2);
    try (var pool = Executors.newFixedThreadPool(2)) {
      List<Future<Integer>> calls = new ArrayList<>();
      for (String path : List.of("/api/lectures/" + lecture.getId() + "/checkins",
          "/api/registrations/" + id + "/checkins")) {
        calls.add(pool.submit(() -> {
          barrier.await(5, TimeUnit.SECONDS);
          return mvc.perform(post(path).header("Authorization", bearer))
              .andReturn().getResponse().getStatus();
        }));
      }
      var results = List.of(calls.getFirst().get(10, TimeUnit.SECONDS),
          calls.getLast().get(10, TimeUnit.SECONDS));
      assertEquals(List.of(200, 409), results.stream().sorted().toList());
    }
    assertEquals(1, jdbc.queryForObject("""
        SELECT COUNT(*) FROM lecture_checkin c
        JOIN participation_process_record p ON p.registration_id=c.registration_id
        JOIN business_status_log b ON b.registration_id=c.registration_id
        WHERE c.registration_id=? AND p.action='CHECK_IN' AND b.to_status='CHECKED_IN'
        """, Integer.class, id));
  }

  @Test
  void auditClockMatchesLectureClock() {
    var lecture = draft();
    assertEquals(LocalDateTime.parse("2035-01-01T09:00:00"),
        lectures.logs(lecture.getId()).getFirst().createdAt());
  }

  @Test
  void organizerCanTraceStatusLogToTheActualRegistration() throws Exception {
    var lecture = move(draft(), "PUBLISH");
    String path = "/api/lectures/" + lecture.getId();
    var response = mvc.perform(post(path + "/registrations")
            .header("Authorization", token("student_01")))
        .andExpect(status().isOk()).andReturn().getResponse();
    int id = json.readTree(response.getContentAsByteArray()).at("/data/id").intValue();
    assertTrue(id > 0);
    mvc.perform(get(path + "/status-logs").header("Authorization", token("organizer_demo")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].registrationId").value(id))
        .andExpect(jsonPath("$.data[0].actorId").value(4))
        .andExpect(jsonPath("$.data[0].toStatus").value("REGISTERED"));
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
  void rejectsUnknownFiltersInsteadOfReturningMisleadingEmptyStatistics() throws Exception {
    String auth = token("organizer_demo");
    for (String path : List.of("/api/statistics/my-lectures?status=FAKE",
        "/api/lectures?category=FAKE", "/api/lectures?page=9223372036854775807")) {
      mvc.perform(get(path).header("Authorization", auth))
          .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40000));
    }
  }

  @Test
  void apiCatalogDescribesAllModulesAndDocumentsFeedback() throws Exception {
    var response = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
        .andReturn().getResponse();
    var spec = json.readTree(response.getContentAsByteArray());
    assertTrue(spec.at("/info/title").asText().contains("讲座签到与反馈"));
    int operations = 0;
    var paths = spec.path("paths").fields();
    while (paths.hasNext()) {
      var entry = paths.next();
      if (!entry.getKey().startsWith("/api/")) continue;
      for (var operation : entry.getValue()) {
        assertFalse(operation.path("summary").asText().isBlank(), entry.getKey());
        operations++;
      }
    }
    assertTrue(operations >= 39);
    assertFalse(spec.at("/paths/~1api~1feedbacks/post/summary").asText().isBlank());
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
        .append(eq(v.getId()), isNull(), eq("LECTURE"), eq("DRAFT"), eq("REG_OPEN"), anyString(),
            any(LocalDateTime.class));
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

  private int sessionUpdates() {
    return jdbc.queryForObject("SHOW SESSION STATUS LIKE 'Com_update'",
        (rs, row) -> rs.getInt(2));
  }

  @org.junit.jupiter.params.ParameterizedTest
  @org.junit.jupiter.params.provider.ValueSource(strings = {"START", "CANCEL"})
  @org.springframework.transaction.annotation.Transactional
  void bulkTransitionsPreserveEveryRecordWithoutPerStudentUpdates(String action) {
    var v = move(draft(), "PUBLISH");
    now("2035-01-01T10:10:00");
    var open = move(v, "OPEN_CHECKIN");
    for (int student = 4; student <= 15; student++) {
      String state = student == 15 ? "CANCELLED" : student < 9 ? "CHECKED_IN" : "REGISTERED";
      jdbc.update("INSERT INTO lecture_registration(lecture_id,student_id,status) VALUES(?,?,?)",
          v.getId(), student, state);
    }
    jdbc.update("INSERT INTO lecture_checkin(registration_id,checked_at)"
        + " SELECT id,'2035-01-01 10:12:00' FROM lecture_registration"
        + " WHERE lecture_id=? AND status='CHECKED_IN'", v.getId());
    now("2035-01-01T10:20:00");
    int before = sessionUpdates();
    move(open, action);
    int writes = sessionUpdates() - before;
    assertEquals(11, jdbc.queryForObject("""
        SELECT COUNT(*) FROM lecture_registration r
        JOIN participation_process_record p ON r.id=p.registration_id
        JOIN business_status_log b ON b.registration_id=r.id AND b.to_status=r.status
        WHERE r.lecture_id=? AND r.student_id<>15 AND r.version=1
          AND p.actor_id=2 AND b.actor_id=2 AND p.remark=b.remark AND p.created_at=b.created_at
        """, Integer.class, v.getId()));
    assertEquals("START".equals(action) ? 5 : 0, jdbc.queryForObject(
        "SELECT COUNT(*) FROM lecture_registration WHERE lecture_id=? AND status='ATTENDED'",
        Integer.class, v.getId()));
    assertEquals("START".equals(action) ? 11 : 0, jdbc.queryForObject(
        "SELECT SUM(eligible_at_cutoff) FROM lecture_registration WHERE lecture_id=?",
        Integer.class, v.getId()));
    assertEquals(0, jdbc.queryForObject(
        "SELECT version FROM lecture_registration WHERE lecture_id=? AND student_id=15",
        Integer.class, v.getId()));
    assertTrue(writes > 0 && writes <= 3, "讲座和两组报名最多执行三次更新，实际 " + writes);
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
    doThrow(new IllegalStateException("模拟缺席日志失败")).when(logger).appendBatch(
        argThat(batch -> batch.lectureId() == v.getId() && "NO_SHOW".equals(batch.target())));
    assertThrows(IllegalStateException.class, () -> move(open, "START"));
    assertEquals("CHECKIN_OPEN", lectures.detail(v.getId()).getStatus());
    assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM business_status_log"
        + " WHERE lecture_id=? AND to_status IN ('ATTENDED','NO_SHOW')", Integer.class, v.getId()));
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
