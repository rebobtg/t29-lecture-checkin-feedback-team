package com.t29.registration;

import java.time.LocalDateTime;

/** 同一讲座内，从同一状态出发的一组报名变更，共享操作人和业务时间。 */
public record RegistrationBatch(
    long lectureId,
    String previous,
    String target,
    int eligible,
    String action,
    String remark,
    long actorId,
    LocalDateTime createdAt) {}
