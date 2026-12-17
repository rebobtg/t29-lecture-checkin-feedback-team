package com.t29.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

public record PageVO<T>(List<T> records, long total, long page, long size) {
  public static <T> PageVO<T> of(IPage<T> p) {
    return new PageVO<>(p.getRecords(), p.getTotal(), p.getCurrent(), p.getSize());
  }
}
