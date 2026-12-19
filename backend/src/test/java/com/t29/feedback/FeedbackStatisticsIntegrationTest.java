package com.t29.feedback;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.t29.mapper.UserMapper;
import com.t29.security.JwtService;
import java.time.*;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@Transactional
@EnabledIfEnvironmentVariable(named = "T29_INTEGRATION_TEST", matches = "true")
class FeedbackStatisticsIntegrationTest {
    @Autowired JdbcTemplate db;
    @Autowired org.mybatis.spring.SqlSessionTemplate sessions;
    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @Autowired UserMapper users;
    @Autowired ObjectMapper json;
    @MockBean Clock clock;
    long lecture;

    @BeforeEach
    void lectureInFeedbackWindow() {
        at("2037-01-11T12:30");
        change("""
            INSERT INTO lecture(title,summary,speaker,category,organizer_id,venue_id,capacity,status,
                  registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline)
            VALUES ('反馈专项测试','测试','测试','测试',2,1,30,'FEEDBACK_OPEN',
                  '2037-01-10 09:00','2037-01-10 10:00','2037-01-11 10:00','2037-01-11 12:00','2037-01-12 12:00')
            """);
        lecture = lastId();
    }
    void at(String local) {
        var zone = ZoneId.of("Asia/Shanghai");
        when(clock.getZone()).thenReturn(zone);
        when(clock.instant()).thenReturn(LocalDateTime.parse(local).atZone(zone).toInstant());
    }
    void change(String sql, Object... args) {
        db.update(sql,args);
        // 用 JDBC 造数后，清理当前测试事务中 MyBatis 的一级缓存。
        sessions.clearCache();
    }
    long lastId() { return db.queryForObject("SELECT LAST_INSERT_ID()", Long.class); }
    long registration(int student, String status, int cutoff) {
        change("""
            INSERT INTO lecture_registration(lecture_id,student_id,status,eligible_at_cutoff,created_at)
            VALUES(?,?,?,?,'2037-01-09 12:00')
            """, lecture, student, status, cutoff);
        return lastId();
    }
    void checkin(long registration) {
        change("INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(?,'2037-01-10 11:00')", registration);
    }
    String token(int user) { return "Bearer " + jwt.issue(users.selectById(user)); }
    ResultActions read(int user, String url) throws Exception {
        return mvc.perform(get("/api" + url).header("Authorization", token(user)));
    }
    ResultActions write(int user, String url, Map<String,Object> body) throws Exception {
        return mvc.perform(post("/api" + url).header("Authorization", token(user))
            .contentType("application/json").content(json.writeValueAsBytes(body)));
    }
    Map<String,Object> rating(Number stars) { return Map.of("lectureId",lecture,"rating",stars,"content","  很有收获  "); }
    String singleStat() { return "/statistics/lectures/" + lecture; }

    @Test
    void singleLectureCountsAbsencesAndCutoffCancellationsAndKeepsZeroDenominatorsNull() throws Exception {
        read(2,singleStat()).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.attendanceRate").value(nullValue()))
            .andExpect(jsonPath("$.data.feedbackRate").value(nullValue()))
            .andExpect(jsonPath("$.data.avgRating").value(nullValue()));
        checkin(registration(4,"ATTENDED",1));
        registration(5,"NO_SHOW",1);
        registration(6,"CANCELLED",0);
        registration(7,"CANCELLED",1);
        read(2,singleStat()).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.registrationBase").value(3))
            .andExpect(jsonPath("$.data.absentCount").value(1))
            .andExpect(jsonPath("$.data.attendanceRate").value(33.3))
            .andExpect(jsonPath("$.data.feedbackRate").value(0.0));
    }

    @Test
    void registeredStudentsAreNotAbsentWhileRegistrationIsOpen() throws Exception {
        change("UPDATE lecture SET status='REG_OPEN' WHERE id=?", lecture);
        registration(4,"REGISTERED",0);
        read(2,singleStat()).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.registrationBase").value(1))
            .andExpect(jsonPath("$.data.absentCount").value(0));
    }

    @Test
    void feedbackRequiresOpenWindowMatchingRegistrationAndRealCheckin() throws Exception {
        long r = registration(4,"ATTENDED",1);
        write(4,"/feedbacks",rating(5)).andExpect(status().isForbidden());
        checkin(r);
        change("UPDATE lecture_registration SET status='NO_SHOW' WHERE id=?", r);
        write(4,"/feedbacks",rating(5)).andExpect(status().isForbidden());
        read(4,"/feedbacks/pending").andExpect(jsonPath("$..lectureId",not(hasItem((int)lecture))));
        change("UPDATE lecture_registration SET status='CHECKED_IN' WHERE id=?", r);
        read(4,"/feedbacks/pending").andExpect(jsonPath("$..lectureId",hasItem((int)lecture)));
        change("UPDATE lecture SET status='IN_PROGRESS' WHERE id=?", lecture);
        write(4,"/feedbacks",rating(5)).andExpect(status().isConflict());
        change("UPDATE lecture SET status='FEEDBACK_OPEN' WHERE id=?", lecture);
        at("2037-01-12T12:00");
        read(4,"/feedbacks/pending").andExpect(jsonPath("$..lectureId",not(hasItem((int)lecture))));
        write(4,"/feedbacks",rating(5)).andExpect(status().isConflict());
    }

    @Test
    void onlyEligibleStudentWritesOnceAndOnlyOwnerOrAdminCanManage() throws Exception {
        checkin(registration(4,"ATTENDED",1));
        write(4,"/feedbacks",rating(5.5)).andExpect(status().isBadRequest());
        write(4,"/feedbacks",rating(6)).andExpect(status().isBadRequest());
        write(5,"/feedbacks",rating(5)).andExpect(status().isForbidden());
        write(2,"/feedbacks",rating(5)).andExpect(status().isForbidden());
        var raw = write(4,"/feedbacks",rating(5)).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsByteArray();
        long id = json.readTree(raw).at("/data/feedbackId").longValue();
        write(4,"/feedbacks",rating(5)).andExpect(status().isConflict());
        read(4,"/feedbacks/pending").andExpect(jsonPath("$..lectureId",not(hasItem((int)lecture))));
        String path = "/feedbacks/" + id;
        read(5,path).andExpect(status().isForbidden());
        read(3,path).andExpect(status().isForbidden());
        read(1,path).andExpect(status().isOk());
        read(4,"/feedbacks/my?lectureTitle=反馈专项测试").andExpect(jsonPath("$.data.total").value(1))
            .andExpect(jsonPath("$.data.records[0].content").value("很有收获"));
        read(5,"/feedbacks/my?lectureTitle=反馈专项测试").andExpect(jsonPath("$.data.total").value(0));
        var reply = Map.<String,Object>of("content","谢谢建议");
        write(3,path+"/reply",reply).andExpect(status().isForbidden());
        write(4,path+"/reply",reply).andExpect(status().isForbidden());
        write(2,path+"/reply",reply).andExpect(status().isOk());
        write(2,path+"/reply",reply).andExpect(status().isConflict());
        read(4,path).andExpect(jsonPath("$.data.replyContent").value("谢谢建议"))
            .andExpect(jsonPath("$.data.replied").value(true));
        var list = "/lectures/" + lecture + "/feedbacks";
        read(3,list).andExpect(status().isForbidden());
        read(1,list+"?hasReply=false").andExpect(jsonPath("$.data.total").value(0))
            .andExpect(jsonPath("$.data.summary.repliedCount").value(1));
        read(2,list+"?rating=5&hasReply=true").andExpect(jsonPath("$.data.total").value(1));
        read(2,singleStat()).andExpect(jsonPath("$.data.ratingDistribution",contains(0,0,0,0,1)))
            .andExpect(jsonPath("$.data.feedbackRate").value(100.0));
        assertEquals(1,db.queryForObject("SELECT COUNT(*) FROM feedback_reply WHERE feedback_id=?",Integer.class,id));
    }

    @Test
    void trendSeparatesRegistrationCheckinAndLectureDaysAndGroupsMondayWeeks() throws Exception {
        change("""
            UPDATE lecture SET start_at='2037-01-12 10:00', end_at='2037-01-12 12:00',
                feedback_deadline='2037-01-13 12:00' WHERE id=?
            """, lecture);
        checkin(registration(4,"ATTENDED",1));
        registration(5,"CANCELLED",0);
        String path = "/statistics/trend?startDate=2037-01-09&endDate=2037-01-12";
        read(2,path).andExpect(status().isForbidden());
        read(1,path).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(3))
            .andExpect(jsonPath("$.data[0].registrationCount").value(1))
            .andExpect(jsonPath("$.data[0].checkinCount").value(0))
            .andExpect(jsonPath("$.data[1].checkinCount").value(1))
            .andExpect(jsonPath("$.data[1].lectureCount").value(0))
            .andExpect(jsonPath("$.data[2].lectureCount").value(1));
        read(1,path+"&granularity=week").andExpect(jsonPath("$.data.length()").value(2))
            .andExpect(jsonPath("$.data[0].date").value("2037-01-05"))
            .andExpect(jsonPath("$.data[0].registrationCount").value(1))
            .andExpect(jsonPath("$.data[0].lectureCount").value(0))
            .andExpect(jsonPath("$.data[1].date").value("2037-01-12"))
            .andExpect(jsonPath("$.data[1].lectureCount").value(1))
            .andExpect(jsonPath("$.data[1].checkinCount").value(0));
        read(1,"/statistics/trend?startDate=2037-01-01&endDate=2037-06-01")
            .andExpect(status().isBadRequest());
    }

    @Test
    void managerViewsRespectRoleAndLectureOwnership() throws Exception {
        read(4,singleStat()).andExpect(status().isForbidden());
        read(3,singleStat()).andExpect(status().isForbidden());
        read(4,"/statistics/overview").andExpect(status().isForbidden());
        read(1,"/statistics/overview").andExpect(status().isOk());
        read(1,"/statistics/my-lectures").andExpect(status().isForbidden());
        read(2,"/statistics/my-lectures?status=FEEDBACK_OPEN").andExpect(jsonPath("$..lectureId",hasItem((int)lecture)));
        read(3,"/statistics/my-lectures?status=FEEDBACK_OPEN").andExpect(jsonPath("$..lectureId",not(hasItem((int)lecture))));
        read(4,"/lectures/manageable").andExpect(status().isForbidden());
        read(2,"/lectures/manageable").andExpect(jsonPath("$..lectureId",hasItem((int)lecture)));
        read(3,"/lectures/manageable").andExpect(jsonPath("$..lectureId",not(hasItem((int)lecture))));
    }
}
