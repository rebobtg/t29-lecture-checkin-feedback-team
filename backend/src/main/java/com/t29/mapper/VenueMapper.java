package com.t29.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.t29.entity.Venue;

public interface VenueMapper extends BaseMapper<Venue> {
  @org.apache.ibatis.annotations.Select("SELECT * FROM venue WHERE id=#{id} FOR UPDATE")
  Venue lock(long id);
}
