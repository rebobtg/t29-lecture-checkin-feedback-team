package com.t29.feedback.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交反馈入参。
 * 注意：registrationId / studentId 不由前端传，后端用"当前用户 + lectureId"反查，
 * 否则等于把伪造参与记录的入口开在参数里。
 */
@Data
public class FeedbackCreateDTO {

    @NotNull(message = "讲座ID不能为空")
    @jakarta.validation.constraints.Positive(message = "讲座ID必须为正数")
    private Long lectureId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低 1 星")
    @Max(value = 5, message = "评分最高 5 星")
    @jakarta.validation.constraints.Digits(integer = 1, fraction = 0, message = "评分必须是整数")
    private java.math.BigDecimal rating;

    @NotBlank(message = "反馈内容不能为空")
    @Size(min = 1, max = 500, message = "反馈内容长度需在 1-500 字之间")
    private String content;
}
