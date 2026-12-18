package com.t29.service;

import com.t29.common.BusinessException;
import com.t29.common.OperationLog;
import com.t29.dto.Requests.VenueInput;
import com.t29.entity.Venue;
import com.t29.mapper.*;
import com.t29.security.CurrentUser;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VenueService {
  private final Clock clock;
  private final VenueMapper venues;
  private final LectureMapper lectures;

  public List<Venue> list() {
    return venues.selectList(null);
  }

  public Venue create(VenueInput r) {
    CurrentUser.requireAdmin();
    Venue v = new Venue();
    apply(v, r);
    v.setCreatedAt(LocalDateTime.now(clock).withNano(0));
    venues.insert(v);
    OperationLog.committed("新增场地 venueId={} actorId={}", v.getId(), CurrentUser.id());
    return v;
  }

  @Transactional(rollbackFor = Exception.class)
  public Venue update(long id, VenueInput r) {
    CurrentUser.requireAdmin();
    Venue v = venues.lock(id);
    if (v == null) throw new BusinessException(404, "场地不存在");
    if (lectures.venueUse(id) > 0 && (r.capacity() < v.getCapacity() || r.enabled() == 0))
      throw new BusinessException(409, "场地存在未结束讲座，不能缩减容量或停用");
    apply(v, r);
    venues.updateById(v);
    OperationLog.committed("修改场地 venueId={} actorId={}", id, CurrentUser.id());
    return v;
  }

  private void apply(Venue v, VenueInput r) {
    v.setName(r.name());
    v.setLocation(r.location());
    v.setCapacity(r.capacity());
    v.setEnabled(r.enabled());
  }
}
