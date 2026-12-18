package com.t29.registration;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.BusinessException;
import com.t29.entity.Lecture;
import com.t29.mapper.LectureMapper;
import com.t29.mapper.RegistrationMapper;
import com.t29.security.CurrentUser;
import com.t29.service.LectureService;
import com.t29.vo.PageVO;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ParticipationService {
  private final RegistrationMapper registrations;
  private final LectureMapper lectures;
  private final LectureService lectureService;
  private final ParticipationTransitions changes;
  private final Clock clock;

  @Transactional
  public RegistrationView register(long lectureId) {
    long studentId = student();
    Lecture lecture = lectureService.lockVisible(lectureId);
    var now = LocalDateTime.now(clock).withNano(0);
    if (!"REG_OPEN".equals(lecture.getStatus()) || !now.isBefore(lecture.getRegistrationDeadline()))
      throw new BusinessException(409, "当前不在报名时段");
    Registration row = registrations.lockStudent(lectureId, studentId);
    if (row != null && !"CANCELLED".equals(row.getStatus())) {
      throw new BusinessException(409, "您已报名，请刷新后查看");
    }
    if (lectures.activeRegistrations(lectureId) >= lecture.getCapacity()) {
      throw new BusinessException(409, "报名名额已满");
    }
    if (row == null) {
      row = new Registration();
      row.setLectureId(lectureId);
      row.setStudentId(studentId);
      row.setStatus("REGISTERED");
      row.setEligibleAtCutoff(0);
      row.setVersion(0);
      row.setCreatedAt(now);
      try {
        registrations.insert(row);
      } catch (DuplicateKeyException ex) {
        throw new BusinessException(409, "您已报名，请刷新后查看");
      }
      changes.trace(row, null, "REGISTER", "学生报名", now);
    } else {
      // 保留原报名编号，报名名单和每日趋势采用本次占用名额的时间。首次报名仍可在历史中查到。
      row.setCreatedAt(now);
      changes.change(row, "REGISTERED", 0, "RE_REGISTER", "学生重新报名", now);
    }
    return registrations.detail(row.getId());
  }

  @Transactional
  public RegistrationView cancel(long id) {
    student();
    Lecture lecture = lockLecture(id);
    Registration row = lockOwn(id);
    var now = LocalDateTime.now(clock).withNano(0);
    if (!"REGISTERED".equals(row.getStatus()) || !"REG_OPEN".equals(lecture.getStatus())
        || !now.isBefore(lecture.getRegistrationDeadline())) {
      throw new BusinessException(409, "只可在报名截止前取消尚未签到的报名");
    }
    changes.change(row, "CANCELLED", 0, "CANCEL", "学生主动取消报名", now);
    return registrations.detail(id);
  }

  @Transactional
  public RegistrationView checkinForLecture(long lectureId) {
    long studentId = student();
    Lecture lecture = lectureService.lockVisible(lectureId);
    Registration row = registrations.lockStudent(lectureId, studentId);
    if (row == null) throw new BusinessException(403, "须先报名才可签到");
    return checkin(lecture, row);
  }

  @Transactional
  public RegistrationView checkinForRegistration(long id) {
    student();
    return checkin(lockLecture(id), lockOwn(id));
  }

  private RegistrationView checkin(Lecture lecture, Registration row) {
    LocalDateTime now = LocalDateTime.now(clock).withNano(0);
    if (!"CHECKIN_OPEN".equals(lecture.getStatus()) || now.isBefore(lecture.getCheckinOpenAt())
        || !now.isBefore(lecture.getStartAt())) {
      throw new BusinessException(409, "当前不在签到时段");
    }
    if (!"REGISTERED".equals(row.getStatus())) throw new BusinessException(409, "当前报名状态不能再次签到");
    try {
      registrations.insertCheckin(row.getId(), now);
    } catch (DuplicateKeyException ex) {
      throw new BusinessException(409, "您已签到");
    }
    changes.change(row, "CHECKED_IN", 1, "CHECK_IN", "学生签到", now);
    return registrations.detail(row.getId());
  }

  private Lecture lockLecture(long registrationId) {
    Lecture lecture = registrations.lockLectureByRegistration(registrationId);
    if (lecture == null) throw new BusinessException(404, "报名不存在");
    return lecture;
  }

  private Registration lockOwn(long id) {
    Registration row = registrations.lockRegistration(id);
    if (row == null) throw new BusinessException(404, "报名不存在");
    requireStudentOwner(row.getStudentId());
    return row;
  }

  public RegistrationView detail(long id) {
    student();
    RegistrationView view = find(id);
    requireStudentOwner(view.getStudentId());
    return view;
  }

  private RegistrationView find(long id) {
    RegistrationView view = registrations.detail(id);
    if (view == null) throw new BusinessException(404, "报名不存在");
    return view;
  }

  public List<ParticipationRecord> history(long id) {
    RegistrationView view = find(id);
    if ("STUDENT".equals(CurrentUser.get().getRole())) {
      requireStudentOwner(view.getStudentId());
    } else {
      lectureService.requireOwner(view.getLectureId());
    }
    return registrations.history(id);
  }

  public PageVO<RegistrationView> mine(long page, long size, String status, Long lectureId) {
    return PageVO.of(registrations.search(new Page<>(page, size), student(), lectureId, status, false));
  }

  @Transactional(readOnly = true)
  public ParticipationOverview overview() {
    long studentId = student();
    ParticipationOverview overview = registrations.mineStats(studentId);
    overview.setNext(registrations.nextUpcoming(studentId, LocalDateTime.now(clock).withNano(0)));
    return overview;
  }

  public PageVO<RegistrationView> roster(long lectureId, long page, long size, String status, boolean checked) {
    lectureService.requireOwner(lectureId);
    return PageVO.of(registrations.search(new Page<>(page, size), null, lectureId, status, checked));
  }

  private long student() {
    if (!"STUDENT".equals(CurrentUser.get().getRole())) throw new BusinessException(403, "需要学生权限");
    return CurrentUser.id();
  }

  private void requireStudentOwner(long studentId) {
    if (studentId != CurrentUser.id()) throw new BusinessException(403, "无权操作他人的报名");
  }
}
