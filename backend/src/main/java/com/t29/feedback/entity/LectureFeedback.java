package com.t29.feedback.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 讲座反馈。万津君拥有唯一写入权。registration_id 唯一约束防重复提交。 */
@Data
@TableName("lecture_feedback")
public class LectureFeedback {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long registrationId;
    private Integer score;
    private String content;
    private LocalDateTime createdAt;
}
