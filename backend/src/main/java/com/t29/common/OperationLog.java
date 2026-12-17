package com.t29.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** 仅记录固定操作名称、编号与状态。事务回滚时不输出成功日志。 */
@Slf4j
public final class OperationLog {
  private OperationLog() {}

  public static void committed(String format, Object... fields) {
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
      log.info(format, fields);
      return;
    }
    TransactionSynchronizationManager.registerSynchronization(
        new TransactionSynchronization() {
          @Override
          public void afterCommit() {
            log.info(format, fields);
          }
        });
  }
}
