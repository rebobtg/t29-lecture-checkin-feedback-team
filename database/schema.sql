-- 在已选中的 MySQL 8 空库执行。脚本不会删除已有表。
SET NAMES utf8mb4;

-- 用户与令牌版本
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(24) NOT NULL UNIQUE COMMENT '登录名',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt散列',
    display_name VARCHAR(40) NOT NULL,
    role VARCHAR(16) NOT NULL,
    enabled TINYINT NOT NULL DEFAULT 1,
    token_version INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_user_role CHECK(role IN ('ADMIN','ORGANIZER','STUDENT')),
    CONSTRAINT ck_user_enabled CHECK(enabled IN (0,1)),
    INDEX idx_user_role(role,enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 场地与可用容量
CREATE TABLE venue (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL UNIQUE,
    location VARCHAR(120) NOT NULL,
    capacity INT NOT NULL,
    enabled TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK(capacity>0),
    CHECK(enabled IN(0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 讲座及各阶段时间窗口
CREATE TABLE lecture (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    summary VARCHAR(2000) NOT NULL,
    speaker VARCHAR(60) NOT NULL,
    category VARCHAR(30) NOT NULL,
    cover_key VARCHAR(24) NOT NULL DEFAULT 'auto' CHECK(cover_key IN('auto','technology','architecture','notebook','library','lecture-hall')),
    organizer_id BIGINT NOT NULL,
    venue_id BIGINT NOT NULL,
    capacity INT NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'DRAFT',
    registration_deadline DATETIME NOT NULL,
    checkin_open_at DATETIME NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NOT NULL,
    feedback_deadline DATETIME NOT NULL,
    version INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(organizer_id) REFERENCES sys_user(id),
    FOREIGN KEY(venue_id) REFERENCES venue(id),
    CHECK(capacity>0),
    CHECK(status IN('DRAFT','REG_OPEN','CHECKIN_OPEN','IN_PROGRESS','FEEDBACK_OPEN','CLOSED','CANCELLED')),
    CHECK(registration_deadline<=checkin_open_at AND checkin_open_at<start_at AND start_at<end_at AND end_at<feedback_deadline),
    INDEX idx_lecture_owner(organizer_id,status,created_at),
    INDEX idx_lecture_status(status,start_at),
    INDEX idx_lecture_venue(venue_id,checkin_open_at,end_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 报名与截止时的应到资格
CREATE TABLE lecture_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    lecture_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    status VARCHAR(24) NOT NULL,
    eligible_at_cutoff TINYINT NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_registration(lecture_id,student_id),
    FOREIGN KEY(lecture_id) REFERENCES lecture(id),
    FOREIGN KEY(student_id) REFERENCES sys_user(id),
    CHECK(status IN('REGISTERED','CHECKED_IN','ATTENDED','CANCELLED','NO_SHOW')),
    INDEX idx_registration_student(student_id,status),
    INDEX idx_registration_status(lecture_id,status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 签到凭据，每条报名最多一次
CREATE TABLE lecture_checkin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    registration_id BIGINT NOT NULL UNIQUE,
    checked_at DATETIME NOT NULL,
    FOREIGN KEY(registration_id) REFERENCES lecture_registration(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 报名处理历史
CREATE TABLE participation_process_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    registration_id BIGINT NOT NULL,
    actor_id BIGINT NOT NULL,
    action VARCHAR(40) NOT NULL,
    remark VARCHAR(300) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(registration_id) REFERENCES lecture_registration(id),
    FOREIGN KEY(actor_id) REFERENCES sys_user(id),
    INDEX idx_process_registration(registration_id,created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 参与者评价
CREATE TABLE lecture_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    registration_id BIGINT NOT NULL UNIQUE,
    score INT NOT NULL,
    content VARCHAR(2000) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(registration_id) REFERENCES lecture_registration(id),
    CHECK(score BETWEEN 1 AND 5),
    INDEX idx_feedback_score(score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 主办方或管理员回复
CREATE TABLE feedback_reply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    feedback_id BIGINT NOT NULL UNIQUE,
    actor_id BIGINT NOT NULL,
    content VARCHAR(2000) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(feedback_id) REFERENCES lecture_feedback(id),
    FOREIGN KEY(actor_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 讲座与报名状态变更日志
CREATE TABLE business_status_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    lecture_id BIGINT NOT NULL,
    registration_id BIGINT NULL,
    business_type VARCHAR(24) NOT NULL,
    from_status VARCHAR(24),
    to_status VARCHAR(24) NOT NULL,
    actor_id BIGINT NOT NULL,
    remark VARCHAR(300) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(lecture_id) REFERENCES lecture(id),
    FOREIGN KEY(registration_id) REFERENCES lecture_registration(id),
    FOREIGN KEY(actor_id) REFERENCES sys_user(id),
    INDEX idx_status_lecture(lecture_id,created_at),
    INDEX idx_status_registration(registration_id,created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
