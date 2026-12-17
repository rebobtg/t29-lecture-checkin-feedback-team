package com.t29.registration;

import com.t29.integration.ParticipationGateway;
import com.t29.mapper.RegistrationMapper;
import com.t29.security.CurrentUser;
import com.t29.service.StatusLogService;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class ParticipationTransitions implements ParticipationGateway {
  private final RegistrationMapper registrations;
  private final StatusLogService logs;
  private final Clock clock;

  public void trace(Registration row, String previous, String action, String remark) {
    registrations.record(row.getId(), CurrentUser.id(), action, remark, LocalDateTime.now(clock));
    logs.append(row.getLectureId(), row.getId(), "REGISTRATION", previous, row.getStatus(), remark);
  }

  public void change(Registration row, String target, int eligible, String action, String remark) {
    String previous = row.getStatus();
    row.setStatus(target);
    row.setEligibleAtCutoff(eligible);
    row.setVersion(row.getVersion() + 1);
    registrations.updateById(row);
    trace(row, previous, action, remark);
  }

  @Override
  public void onStart(long lectureId) {
    // 调用者已经锁住讲座；按报名编号逐行处理，统一固定本场应到分母。
    for (Registration row : registrations.activeLocked(lectureId)) {
      if ("CHECKED_IN".equals(row.getStatus())) {
        change(row, "ATTENDED", 1, "ATTEND", "讲座开始，确认到场");
      } else {
        change(row, "NO_SHOW", 1, "NO_SHOW", "签到截止，未到场");
      }
    }
  }

  @Override
  public void onCancel(long lectureId) {
    for (Registration row : registrations.activeLocked(lectureId)) {
      change(row, "CANCELLED", 0, "LECTURE_CANCEL", "讲座已取消");
    }
  }
}
