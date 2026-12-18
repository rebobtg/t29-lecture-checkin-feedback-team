package com.t29.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.BusinessException;
import com.t29.common.OperationLog;
import com.t29.dto.Requests.*;
import com.t29.entity.*;
import com.t29.integration.ParticipationGateway;
import com.t29.mapper.*;
import com.t29.security.CurrentUser;
import com.t29.vo.*;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LectureService {
  private final java.time.Clock clock;
  private final LectureMapper lectures;
  private final VenueMapper venues;
  private final StatusLogMapper logMapper;
  private final StatusLogService logs;
  private final ParticipationGateway participation;

  public PageVO<LectureVO> list(
      long page, long size, String keyword, String status, String category) {
    return list(page, size, keyword, status, category, null);
  }

  public PageVO<LectureVO> list(
      long page,
      long size,
      String keyword,
      String status,
      String category,
      java.time.LocalDate onDate) {
    var u = CurrentUser.get();
    return PageVO.of(
        lectures.search(
            new Page<LectureVO>(page, size),
            "ORGANIZER".equals(u.getRole()) ? u.getId() : null,
            "STUDENT".equals(u.getRole()),
            keyword,
            status,
            category,
            onDate == null ? null : onDate.atStartOfDay(),
            onDate == null ? null : onDate.plusDays(1).atStartOfDay()));
  }

  public LectureVO detail(long id) {
    Lecture l = found(id);
    readable(l);
    return lectures.detail(id);
  }

  public List<StatusLogVO> logs(long id) {
    Lecture l = found(id);
    owner(l);
    return logMapper.lectureLogs(id);
  }

  public List<Map<String, Object>> overview() {
    CurrentUser.manager();
    return lectures.overview(CurrentUser.admin() ? null : CurrentUser.id());
  }

  @Transactional(rollbackFor = Exception.class)
  public LectureVO create(LectureInput r) {
    CurrentUser.manager();
    validate(r);
    Lecture l = new Lecture();
    fill(l, r);
    l.setOrganizerId(CurrentUser.id());
    l.setStatus("DRAFT");
    l.setVersion(0);
    l.setCreatedAt(LocalDateTime.now(clock).withNano(0));
    lectures.insert(l);
    OperationLog.committed("创建草稿 lectureId={} actorId={}", l.getId(), CurrentUser.id());
    logs.append(l.getId(), null, "LECTURE", null, "DRAFT", "创建讲座草稿");
    return lectures.detail(l.getId());
  }

  @Transactional(rollbackFor = Exception.class)
  public LectureVO update(long id, LectureInput r) {
    Lecture l = lectures.lock(id);
    if (l == null) throw new BusinessException(404, "讲座不存在");
    owner(l);
    if (!"DRAFT".equals(l.getStatus())) throw new BusinessException(409, "仅草稿可修改，发布后的信息保持稳定");
    if (r.version() == null || !r.version().equals(l.getVersion()))
      throw new BusinessException(409, "数据已更新，请刷新后重试");
    validate(r);
    fill(l, r);
    OperationLog.committed("更新草稿 lectureId={} actorId={}", id, CurrentUser.id());
    l.setVersion(l.getVersion() + 1);
    lectures.updateById(l);
    return lectures.detail(id);
  }

  @Transactional(rollbackFor = Exception.class)
  public LectureVO transition(long id, Transition r) {
    Lecture l = lectures.lock(id);
    if (l == null) throw new BusinessException(404, "讲座不存在");
    owner(l);
    if (!r.version().equals(l.getVersion())) throw new BusinessException(409, "状态已更新，请刷新后重试");
    String from = l.getStatus(), to = LecturePolicy.next(from, r.action());
    LocalDateTime now = LocalDateTime.now(clock).withNano(0);
    switch (r.action()) {
      case "PUBLISH" -> {
        Venue v = venues.lock(l.getVenueId());
        if (v == null || v.getEnabled() != 1 || v.getCapacity() < l.getCapacity())
          throw new BusinessException(409, "场地不可用或容量不足");
        if (!now.isBefore(l.getRegistrationDeadline()))
          throw new BusinessException(409, "报名截止时间已过，请先修改草稿");
        if (lectures.conflicts(l.getVenueId(), id, l.getCheckinOpenAt(), l.getEndAt()) > 0)
          throw new BusinessException(409, "场地在该时间段已有讲座");
      }
      case "OPEN_CHECKIN" -> {
        if (now.isBefore(l.getCheckinOpenAt()) || !now.isBefore(l.getStartAt()))
          throw new BusinessException(409, "请在预定签到时段开放签到");
      }
      case "START" -> {
        if (now.isBefore(l.getStartAt()) || !now.isBefore(l.getEndAt()))
          throw new BusinessException(409, "请在预定授课时段开始讲座");
        participation.onStart(id);
      }
      case "FINISH" -> {
        if (now.isBefore(l.getEndAt())) throw new BusinessException(409, "尚未到预定结束时间");
      }
      case "CLOSE" -> {
        if (now.isBefore(l.getFeedbackDeadline())) throw new BusinessException(409, "反馈期限尚未结束");
      }
      case "CANCEL" -> participation.onCancel(id);
    }
    l.setStatus(to);
    l.setVersion(l.getVersion() + 1);
    lectures.updateById(l);
    logs.append(id, null, "LECTURE", from, to, r.remark());
    OperationLog.committed("讲座状态变更 lectureId={} actorId={} from={} to={}", id, CurrentUser.id(), from, to);
    return lectures.detail(id);
  }

  /** 学生写入前按统一顺序锁定讲座，沿用详情页的可见范围。 */
  @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
  public Lecture lockVisible(long id) {
    Lecture l = lectures.lock(id);
    if (l == null) throw new BusinessException(404, "讲座不可见");
    readable(l);
    return l;
  }

  /** 供报名模块调用；必须在外层事务中调用并遵守统一锁顺序。 */
  @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
  public Lecture lockForRegistration(long id) {
    Lecture l = lectures.lock(id);
    if (l == null) throw new BusinessException(404, "讲座不存在");
    if (!"REG_OPEN".equals(l.getStatus())
        || !LocalDateTime.now(clock).isBefore(l.getRegistrationDeadline()))
      throw new BusinessException(409, "当前不在报名时段");
    return l;
  }

  public void requireOwner(long id) {
    owner(found(id));
  }

  private Lecture found(long id) {
    Lecture l = lectures.selectById(id);
    if (l == null) throw new BusinessException(404, "讲座不存在");
    return l;
  }

  private void readable(Lecture l) {
    if ("STUDENT".equals(CurrentUser.get().getRole())) {
      if (Set.of("DRAFT", "CANCELLED").contains(l.getStatus()))
        throw new BusinessException(404, "讲座不可见");
    } else owner(l);
  }

  private void owner(Lecture l) {
    CurrentUser.manager();
    if (!CurrentUser.admin() && !l.getOrganizerId().equals(CurrentUser.id()))
      throw new BusinessException(403, "无权操作其他主办方的讲座");
  }

  private void validate(LectureInput r) {
    Venue v = venues.selectById(r.venueId());
    if (v == null || v.getEnabled() != 1) throw new BusinessException(400, "请选择可用场地");
    if (r.capacity() > v.getCapacity()) throw new BusinessException(400, "报名上限不能超过场地容量");
    // DATETIME 按整秒存储，避免两个不同的时间点入库后合并为同一秒。
    for (var time : List.of(r.registrationDeadline(), r.checkinOpenAt(), r.startAt(),
        r.endAt(), r.feedbackDeadline())) {
      if (time.getNano() != 0 || time.getYear() < 1000 || time.getYear() > 9999)
        throw new BusinessException(400, "讲座时间精确到秒，年份范围为 1000 至 9999");
    }
    if (r.registrationDeadline().isAfter(r.checkinOpenAt())
        || !r.checkinOpenAt().isBefore(r.startAt())
        || !r.startAt().isBefore(r.endAt())
        || !r.endAt().isBefore(r.feedbackDeadline()))
      throw new BusinessException(400, "时间须满足 报名截止≤签到开始＜授课开始＜授课结束＜反馈截止");
    if (!r.registrationDeadline().isAfter(LocalDateTime.now(clock).withNano(0)))
      throw new BusinessException(400, "报名截止必须晚于当前时间");
  }

  private void fill(Lecture l, LectureInput r) {
    l.setTitle(r.title());
    l.setSummary(r.summary());
    l.setSpeaker(r.speaker());
    l.setCategory(r.category());
    l.setCoverKey(r.coverKey() == null ? "auto" : r.coverKey());
    l.setVenueId(r.venueId());
    l.setCapacity(r.capacity());
    l.setRegistrationDeadline(r.registrationDeadline());
    l.setCheckinOpenAt(r.checkinOpenAt());
    l.setStartAt(r.startAt());
    l.setEndAt(r.endAt());
    l.setFeedbackDeadline(r.feedbackDeadline());
  }
}
