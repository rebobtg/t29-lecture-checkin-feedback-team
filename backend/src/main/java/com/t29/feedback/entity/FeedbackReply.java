package com.t29.feedback.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 反馈回复。万津君拥有唯一写入权。feedback_id 唯一约束保证一条反馈一条回复。 */
@Data
@TableName("feedback_reply")
public class FeedbackReply {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long feedbackId;
    private Long actorId;
    private String content;
    private LocalDateTime createdAt;
}
