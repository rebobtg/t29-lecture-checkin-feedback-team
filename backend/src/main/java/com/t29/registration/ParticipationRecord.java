package com.t29.registration;

import java.time.LocalDateTime;

public record ParticipationRecord(long id, long actorId, String actorName, String action,
                                  String remark, LocalDateTime createdAt) {}
