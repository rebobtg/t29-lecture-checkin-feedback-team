package com.t29.integration;

/** 唐宇杰实现本接口后替换默认保护实现。必须加入调用方事务，先锁讲座再锁报名。 */
public interface ParticipationGateway {
  void onStart(long lectureId);

  void onCancel(long lectureId);
}
