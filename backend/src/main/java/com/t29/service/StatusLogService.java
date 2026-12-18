package com.t29.service;

import com.t29.entity.StatusLog;
import com.t29.mapper.StatusLogMapper;
import com.t29.registration.RegistrationBatch;
import com.t29.security.CurrentUser;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@RequiredArgsConstructor
public class StatusLogService {
  private final StatusLogMapper mapper;

  @Transactional(propagation = Propagation.MANDATORY)
  public int appendBatch(RegistrationBatch batch) {
    return mapper.insertBatch(batch);
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public void append(long lectureId, Long registrationId, String type, String from, String to,
      String remark, LocalDateTime now) {
    StatusLog l = new StatusLog();
    l.setLectureId(lectureId);
    l.setRegistrationId(registrationId);
    l.setBusinessType(type);
    l.setFromStatus(from);
    l.setToStatus(to);
    l.setActorId(CurrentUser.id());
    l.setRemark(remark);
    l.setCreatedAt(now);
    mapper.insert(l);
  }
}
