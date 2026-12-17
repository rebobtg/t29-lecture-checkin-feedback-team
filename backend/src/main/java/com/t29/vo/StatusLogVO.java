package com.t29.vo;

import com.t29.entity.StatusLog;
import java.time.LocalDateTime;

public record StatusLogVO(
    Long id,
    String businessType,
    String fromStatus,
    String toStatus,
    Long actorId,
    String remark,
    LocalDateTime createdAt,
    String actorName,
    String actorRole) {
  public static StatusLogVO of(StatusLog l) {
    return new StatusLogVO(
        l.getId(),
        l.getBusinessType(),
        l.getFromStatus(),
        l.getToStatus(),
        l.getActorId(),
        l.getRemark(),
        l.getCreatedAt(),
        null,
        null);
  }
}
