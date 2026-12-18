package com.t29.config;

import java.time.LocalDateTime;
import com.t29.common.BusinessException;
import com.t29.integration.ParticipationGateway;
import com.t29.mapper.LectureMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.*;

@Configuration
public class IntegrationConfig {
  @Bean
  @ConditionalOnMissingBean(ParticipationGateway.class)
  ParticipationGateway participationGateway(LectureMapper m) {
    return new ParticipationGateway() {
      private void guard(long id) {
        if (m.activeRegistrations(id) > 0)
          throw new BusinessException(409, "参与记录处理服务尚未接入，当前操作暂不可用");
      }

      public void onStart(long id, LocalDateTime now) {
        guard(id);
      }

      public void onCancel(long id, LocalDateTime now) {
        guard(id);
      }
    };
  }
}
