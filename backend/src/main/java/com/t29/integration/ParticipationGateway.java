package com.t29.integration;

import java.time.LocalDateTime;
/** 讲座开讲或取消时，在调用方事务内处理报名，始终先锁讲座。 */
public interface ParticipationGateway {
  void onStart(long lectureId, LocalDateTime now);

  void onCancel(long lectureId, LocalDateTime now);
}
