package com.t29.registration;

import com.t29.common.OperationLog;
import com.t29.integration.ParticipationGateway;
import com.t29.mapper.RegistrationMapper;
import com.t29.security.CurrentUser;
import com.t29.service.StatusLogService;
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

  public void trace(Registration row, String previous, String action, String remark,
      LocalDateTime now) {
    registrations.record(row.getId(), CurrentUser.id(), action, remark, now);
    logs.append(row.getLectureId(), row.getId(), "REGISTRATION", previous, row.getStatus(), remark, now);
    OperationLog.committed("报名变更 lectureId={} registrationId={} actorId={} action={}",
        row.getLectureId(), row.getId(), CurrentUser.id(), action);
  }

  public void change(Registration row, String target, int eligible, String action, String remark,
      LocalDateTime now) {
    String previous = row.getStatus();
    row.setStatus(target);
    row.setEligibleAtCutoff(eligible);
    row.setVersion(row.getVersion() + 1);
    registrations.updateById(row);
    trace(row, previous, action, remark, now);
  }

  @Override
  public void onStart(long lectureId, LocalDateTime now) {
    apply(new RegistrationBatch(lectureId, "CHECKED_IN", "ATTENDED", 1, "ATTEND",
        "讲座开始，确认到场", CurrentUser.id(), now));
    apply(new RegistrationBatch(lectureId, "REGISTERED", "NO_SHOW", 1, "NO_SHOW",
        "签到截止，未到场", CurrentUser.id(), now));
  }

  @Override
  public void onCancel(long lectureId, LocalDateTime now) {
    for (String previous : java.util.List.of("CHECKED_IN", "REGISTERED")) {
      apply(new RegistrationBatch(lectureId, previous, "CANCELLED", 0, "LECTURE_CANCEL",
          "讲座已取消", CurrentUser.id(), now));
    }
  }

  private void apply(RegistrationBatch batch) {
    // 所有写操作先锁定同一讲座。按原状态生成两份历史，再更新报名，任一步失败均回滚。
    int records = registrations.recordBatch(batch);
    if (records == 0) return;
    if (logs.appendBatch(batch) != records || registrations.transitionBatch(batch) != records) {
      throw new IllegalStateException("报名、处理记录与状态日志的变更数量不一致");
    }
    OperationLog.committed("批量处理报名 lectureId={} actorId={} action={} count={}",
        batch.lectureId(), batch.actorId(), batch.action(), records);
  }
}
