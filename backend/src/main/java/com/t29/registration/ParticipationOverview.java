package com.t29.registration;

import lombok.Data;

@Data
public class ParticipationOverview {
  private long total;
  private long registered;
  private long checkedIn;
  private long attended;
  private long noShow;
  private long cancelled;
  private RegistrationView next;
}
