package com.t29.vo;

import com.t29.entity.Venue;

public record VenueVO(Long id, String name, String location, Integer capacity, Integer enabled) {
  public static VenueVO of(Venue v) {
    return new VenueVO(v.getId(), v.getName(), v.getLocation(), v.getCapacity(), v.getEnabled());
  }
}
