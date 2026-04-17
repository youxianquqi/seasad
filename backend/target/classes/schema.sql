CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(128) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(128) NOT NULL,
    avatar VARCHAR(255),
    role VARCHAR(32) NOT NULL,
    school VARCHAR(128),
    org_type VARCHAR(64),
    status VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    last_login_at DATETIME
);

CREATE TABLE IF NOT EXISTS club (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    school VARCHAR(128),
    description TEXT,
    avatar VARCHAR(255),
    owner_id BIGINT NOT NULL,
    cert_status VARCHAR(32) NOT NULL,
    member_count INT NOT NULL DEFAULT 0,
    activity_score INT NOT NULL DEFAULT 0,
    visibility VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS club_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    club_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL,
    UNIQUE KEY uk_club_user (club_id, user_id)
);

CREATE TABLE IF NOT EXISTS activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    club_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT,
    start_time DATETIME,
    end_time DATETIME,
    location VARCHAR(255),
    capacity INT,
    registered_count INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS activity_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    activity_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL,
    UNIQUE KEY uk_activity_user (activity_id, user_id)
);

CREATE TABLE IF NOT EXISTS recruitment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    publisher_id BIGINT NOT NULL,
    publisher_type VARCHAR(32) NOT NULL,
    type VARCHAR(32) NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT,
    location VARCHAR(255),
    deadline DATETIME,
    salary VARCHAR(128),
    status VARCHAR(32) NOT NULL,
    audit_status VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS recruitment_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recruitment_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    note TEXT,
    status VARCHAR(32) NOT NULL,
    reviewed_at DATETIME,
    reviewed_by BIGINT,
    created_at DATETIME NOT NULL,
    UNIQUE KEY uk_recruitment_applicant (recruitment_id, applicant_id)
);

-- Migration: ensure reviewed_at and reviewed_by columns exist
-- Run manually if these columns are missing:
-- ALTER TABLE recruitment_application ADD COLUMN IF NOT EXISTS reviewed_at DATETIME;
-- ALTER TABLE recruitment_application ADD COLUMN IF NOT EXISTS reviewed_by BIGINT;

CREATE TABLE IF NOT EXISTS knowledge_article (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    club_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    content LONGTEXT,
    author_id BIGINT NOT NULL,
    visibility VARCHAR(32) NOT NULL,
    audit_status VARCHAR(32) NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    like_count INT NOT NULL DEFAULT 0,
    published_at DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS conversation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user1_id BIGINT NOT NULL,
    user2_id BIGINT NOT NULL,
    scene_type VARCHAR(64),
    scene_id BIGINT,
    last_message_at DATETIME,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    message_type VARCHAR(32) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL
);
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(32) NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    biz_type VARCHAR(32),
    biz_id BIGINT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    KEY idx_user_is_read (user_id, is_read),
    KEY idx_user_created (user_id, created_at)
);

CREATE TABLE IF NOT EXISTS club_certification_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    club_id BIGINT NOT NULL,
    materials_json LONGTEXT,
    status VARCHAR(32) NOT NULL,
    reviewer_id BIGINT,
    reviewed_at DATETIME,
    remark TEXT,
    created_at DATETIME NOT NULL,
    KEY idx_club_status (club_id, status)
);

CREATE TABLE IF NOT EXISTS report_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    target_type VARCHAR(32) NOT NULL,
    target_id BIGINT NOT NULL,
    reason_type VARCHAR(32) NOT NULL,
    content TEXT,
    process_status VARCHAR(32) NOT NULL,
    processor_id BIGINT,
    processed_at DATETIME,
    result_note TEXT,
    created_at DATETIME NOT NULL,
    KEY idx_target (target_type, target_id),
    KEY idx_reporter (reporter_id),
    KEY idx_status (process_status)
);

CREATE TABLE IF NOT EXISTS ranking_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    period VARCHAR(50) NOT NULL UNIQUE COMMENT '期次标识，如 2026-04-week1, 2026-04-month',
    ranking_data LONGTEXT NOT NULL COMMENT '完整排行数据的 JSON',
    snapshot_date DATETIME COMMENT '快照时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_period (period)
) COMMENT='排行榜历史快照';

CREATE TABLE IF NOT EXISTS tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL UNIQUE,
    category VARCHAR(64) COMMENT '标签分类，如 recruitment, club, activity',
    usage_count INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tag_relation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tag_id BIGINT NOT NULL,
    target_type VARCHAR(64) NOT NULL COMMENT '关联目标类型，如 recruitment, club, article',
    target_id BIGINT NOT NULL,
    UNIQUE KEY uk_tag_target (tag_id, target_type, target_id),
    KEY idx_target (target_type, target_id)
);
