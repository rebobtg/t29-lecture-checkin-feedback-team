# 知会 · 讲座签到与反馈平台数据库设计

## 实体关系

![九张表的实体关系和十三条外键](lecture-er.png)

[查看大图](lecture-er.png) · [Mermaid 图源](lecture-er.mmd) · [建表脚本](../database/schema.sql) · [模拟数据](../database/seed.sql) · [核对脚本](../database/verify.sql)

图中 PK、FK 和 UK 分别表示主键、外键与唯一键。圆圈表示可选，竖线表示一个，分叉表示多个。学生和讲座通过报名单建立多对多关系。每条报名最多关联一份签到凭据和一条反馈，每条反馈最多关联一次回复。状态日志始终关联讲座，只有报名状态变更才关联报名单。

## 数据字典

MySQL 8，InnoDB，字符集 utf8mb4。下列条数为在空库依次执行建表和模拟数据脚本后、运行任何写入测试前的结果。各表 id 均为 BIGINT 自增主键。DATETIME 保存北京时间，精确到秒。所有可空字段均明确标注。外键由 InnoDB 校验，禁止删除仍被引用的父记录。

### 1. 用户与账号权限 · `sys_user`

初始 15 条。登录名唯一。`idx_user_role(role, enabled)` 支持按角色与启用状态筛选。改密、调整角色或启停账号时递增凭证版本，拦截器比对令牌中的版本。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `username` | VARCHAR(24) | 非空，唯一 | 登录名 |
| `password_hash` | VARCHAR(100) | 非空 | BCrypt 密码散列 |
| `display_name` | VARCHAR(40) | 非空 | 模拟显示名称 |
| `role` | VARCHAR(16) | 非空 | 学生、主办方或管理员 |
| `enabled` | TINYINT | 非空，默认 `1` | 是否启用 |
| `token_version` | INT | 非空，默认 `0` | 凭证版本 |
| `created_at` | DATETIME | 非空，默认 `CURRENT_TIMESTAMP` | 创建时间 |

### 2. 讲座场地 · `venue`

初始 10 条。场地名称唯一，容量为正。发布时锁定场地并复核容量与时间冲突。有未结束讲座时不能缩容或停用。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `name` | VARCHAR(80) | 非空，唯一 | 场地名称 |
| `location` | VARCHAR(120) | 非空 | 场地位置 |
| `capacity` | INT | 非空 | 最大容纳人数 |
| `enabled` | TINYINT | 非空，默认 `1` | 是否启用 |
| `created_at` | DATETIME | 非空，默认 `CURRENT_TIMESTAMP` | 创建时间 |

### 3. 讲座 · `lecture`

初始 12 条。`idx_lecture_owner(organizer_id, status, created_at)` 用于主办方列表，`idx_lecture_status(status, start_at)` 支持状态与日期筛选，`idx_lecture_venue(venue_id, checkin_open_at, end_at)` 用于排查占用冲突。占用区间为 [签到开始, 授课结束)，首尾相接可共用场地。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `title` | VARCHAR(100) | 非空 | 讲座标题 |
| `summary` | VARCHAR(2000) | 非空 | 讲座简介 |
| `speaker` | VARCHAR(60) | 非空 | 模拟主讲人 |
| `category` | VARCHAR(30) | 非空 | 讲座类别 |
| `cover_key` | VARCHAR(24) | 非空，默认 `'auto'` | 封面标识 |
| `organizer_id` | BIGINT | 非空，引用 `sys_user.id` | 主办人 |
| `venue_id` | BIGINT | 非空，引用 `venue.id` | 场地 |
| `capacity` | INT | 非空 | 报名上限 |
| `status` | VARCHAR(24) | 非空，默认 `'DRAFT'` | 当前讲座阶段 |
| `registration_deadline` | DATETIME | 非空 | 报名截止 |
| `checkin_open_at` | DATETIME | 非空 | 签到开始 |
| `start_at` | DATETIME | 非空 | 开讲时间 |
| `end_at` | DATETIME | 非空 | 授课结束 |
| `feedback_deadline` | DATETIME | 非空 | 反馈截止 |
| `version` | INT | 非空，默认 `0` | 用于拒绝过期修改和重复流转 |
| `created_at` | DATETIME | 非空，默认 `CURRENT_TIMESTAMP` | 草稿创建时间 |

### 4. 报名单 · `lecture_registration`

初始 15 条。`uk_registration(lecture_id, student_id)` 只允许每场每人一条报名。`idx_registration_student(student_id, status)` 服务于“我的活动”，`idx_registration_status(lecture_id, status)` 服务于名额统计、名单和批量变更。取消再报名复用原编号，首次操作时间保留在处理记录中。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `lecture_id` | BIGINT | 非空，引用 `lecture.id` | 所属讲座 |
| `student_id` | BIGINT | 非空，引用 `sys_user.id` | 报名学生 |
| `status` | VARCHAR(24) | 非空 | 报名状态 |
| `eligible_at_cutoff` | TINYINT | 非空，默认 `0` | 是否计入截止时的应到人数 |
| `version` | INT | 非空，默认 `0` | 变更次数 |
| `created_at` | DATETIME | 非空，默认 `CURRENT_TIMESTAMP` | 最近一次有效报名时间 |

### 5. 签到凭据 · `lecture_checkin`

初始 12 条。报名编号具有唯一约束。两个签到入口共用同一个业务方法，均要求当前学生拥有报名，且当前时间处于 [签到开始, 开讲时间)。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `registration_id` | BIGINT | 非空，引用 `lecture_registration.id`，唯一 | 关联报名单 |
| `checked_at` | DATETIME | 非空 | 实际签到时间 |

### 6. 参与处理历史 · `participation_process_record`

初始 39 条。`idx_process_registration(registration_id, created_at)` 支持按报名查询处理时间线。同一秒内按主键排序。操作包括报名、取消、重报、签到、到场、缺席和整场取消。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `registration_id` | BIGINT | 非空，引用 `lecture_registration.id` | 关联报名单 |
| `actor_id` | BIGINT | 非空，引用 `sys_user.id` | 执行操作的用户 |
| `action` | VARCHAR(40) | 非空 | 操作标识 |
| `remark` | VARCHAR(300) | 非空 | 操作说明 |
| `created_at` | DATETIME | 非空，默认 `CURRENT_TIMESTAMP` | 操作时间 |

### 7. 讲座反馈 · `lecture_feedback`

初始 10 条。报名编号唯一，评分通过 CHECK 约束限制为 1 至 5。`idx_feedback_score(score)` 支持按评分筛选。提交时校验有效签到凭据、本人身份与反馈窗口。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `registration_id` | BIGINT | 非空，引用 `lecture_registration.id`，唯一 | 关联报名单 |
| `score` | INT | 非空 | 整数星级 |
| `content` | VARCHAR(2000) | 非空 | 学生评价 |
| `created_at` | DATETIME | 非空，默认 `CURRENT_TIMESTAMP` | 评价时间 |

### 8. 反馈回复 · `feedback_reply`

初始 10 条。反馈编号唯一。仅所属主办方或管理员可回复，同一条评价最多回复一次。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `feedback_id` | BIGINT | 非空，引用 `lecture_feedback.id`，唯一 | 关联反馈 |
| `actor_id` | BIGINT | 非空，引用 `sys_user.id` | 回复人 |
| `content` | VARCHAR(2000) | 非空 | 回复内容 |
| `created_at` | DATETIME | 非空，默认 `CURRENT_TIMESTAMP` | 回复时间 |

### 9. 业务状态变更日志 · `business_status_log`

初始 81 条。`idx_status_lecture(lecture_id, created_at)` 和 `idx_status_registration(registration_id, created_at)` 分别支持按讲座和报名追溯。讲座日志不带报名编号，首次创建无前态。

| 字段 | 类型 | 约束 | 用途 |
|---|---|---|---|
| `id` | BIGINT | 主键 | 自增主键 |
| `lecture_id` | BIGINT | 非空，引用 `lecture.id` | 关联讲座 |
| `registration_id` | BIGINT | 可空，引用 `lecture_registration.id` | 关联报名单 |
| `business_type` | VARCHAR(24) | 非空 | LECTURE 或 REGISTRATION |
| `from_status` | VARCHAR(24) | 可空 | 变更前状态 |
| `to_status` | VARCHAR(24) | 非空 | 变更后状态 |
| `actor_id` | BIGINT | 非空，引用 `sys_user.id` | 操作人 |
| `remark` | VARCHAR(300) | 非空 | 变更原因 |
| `created_at` | DATETIME | 非空，默认 `CURRENT_TIMESTAMP` | 操作时间 |

## 事务与统计口径

- **报名抢位**。先锁讲座行，再查该学生的报名记录并统计已占名额。最后一个名额被占用后，后续请求重新检查容量并返回 409。联合唯一键另行阻止重复记录。
- **开讲结算**。处于 CHECKED_IN 的报名转为 ATTENDED，REGISTERED 转为 NO_SHOW，已取消报名保持不变。每组先写处理历史与状态日志，再更新报名并核对影响行数。任一步失败时，外层讲座事务一并回滚。
- **到场率**。签到人数除以有效应到人数。开讲后缺席者计入分母，截止前取消者不计入，整场取消不计入任何应到人数。反馈率为反馈数除以签到数，平均分为总星数除以反馈数。分母为零时返回 null。
- **趋势**。报名、签到、开讲分别按有效报名时间、实际签到时间和计划开讲时间归入对应日期。按周查询以周一为起点。跨日重新报名只计入最新一次有效报名日，操作历史保留原始日期。
- **示例核对**。在初始教学数据中，9 号讲座有 1 人到场、1 人缺席，到场率为 50%。12 号讲座有 10 条评价，评分总和为 40，均分为 4.0。
