-- YouChat Server MySQL Schema (used when SPRING_PROFILES_ACTIVE=mysql)

CREATE TABLE IF NOT EXISTS `user` (
    `uid` VARCHAR(32) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `nick_name` VARCHAR(64) NOT NULL,
    `privacy_level` INT NOT NULL DEFAULT 1,
    `gender` INT NOT NULL DEFAULT 2,
    `password` VARCHAR(255) NOT NULL,
    `introduction` VARCHAR(512) NULL,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL,
    `last_login_time` DATETIME NULL,
    `last_logout_time` BIGINT NULL,
    `area_name` VARCHAR(128) NULL,
    `area_code` VARCHAR(32) NULL,
    PRIMARY KEY (`uid`),
    UNIQUE KEY `uk_user_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `unique_uid` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `uid` VARCHAR(32) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `status` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_unique_uid_email` (`email`),
    UNIQUE KEY `uk_unique_uid_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_group` (
    `gid` VARCHAR(32) NOT NULL,
    `group_name` VARCHAR(128) NOT NULL,
    `group_notice` VARCHAR(1024) NULL,
    `owner_uid` VARCHAR(32) NOT NULL,
    `privacy_level` INT NOT NULL DEFAULT 1,
    `status` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL,
    `update_time` DATETIME NOT NULL,
    PRIMARY KEY (`gid`),
    KEY `idx_group_owner` (`owner_uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `contact` (
    `uid` VARCHAR(32) NOT NULL,
    `contact_id` VARCHAR(32) NOT NULL,
    `contact_type` INT NOT NULL,
    `create_time` DATETIME NOT NULL,
    `status` INT NOT NULL DEFAULT 0,
    `update_time` DATETIME NOT NULL,
    PRIMARY KEY (`uid`, `contact_id`),
    KEY `idx_contact_target` (`contact_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `contact_apply` (
    `apply_id` BIGINT NOT NULL AUTO_INCREMENT,
    `applicant_id` VARCHAR(32) NOT NULL,
    `contact_id` VARCHAR(32) NOT NULL,
    `contact_type` INT NOT NULL,
    `apply_time` DATETIME NOT NULL,
    `status` INT NOT NULL DEFAULT 0,
    `operator_id` VARCHAR(32) NULL,
    `apply_info` VARCHAR(512) NULL,
    PRIMARY KEY (`apply_id`),
    KEY `idx_apply_contact` (`contact_id`),
    KEY `idx_apply_applicant` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `conversation` (
    `conversation_id` VARCHAR(96) NOT NULL,
    `type` VARCHAR(16) NOT NULL,
    `participant_ids` VARCHAR(1024) NOT NULL,
    `last_seq` BIGINT NOT NULL DEFAULT 0,
    `last_message_preview` VARCHAR(255) NULL,
    `last_message_sender_uid` VARCHAR(32) NULL,
    `last_message_time` BIGINT NOT NULL DEFAULT 0,
    `created_at` BIGINT NOT NULL,
    `updated_at` BIGINT NOT NULL,
    PRIMARY KEY (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_conversation` (
    `uid` VARCHAR(32) NOT NULL,
    `conversation_id` VARCHAR(96) NOT NULL,
    `peer_uid` VARCHAR(32) NULL,
    `type` VARCHAR(16) NOT NULL,
    `unread_count` INT NOT NULL DEFAULT 0,
    `last_read_seq` BIGINT NOT NULL DEFAULT 0,
    `last_seq` BIGINT NOT NULL DEFAULT 0,
    `last_message_preview` VARCHAR(255) NULL,
    `last_message_sender_uid` VARCHAR(32) NULL,
    `last_message_time` BIGINT NOT NULL DEFAULT 0,
    `updated_at` BIGINT NOT NULL,
    PRIMARY KEY (`uid`, `conversation_id`),
    KEY `idx_user_conv_time` (`uid`, `last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `chat_message` (
    `msg_id` VARCHAR(64) NOT NULL,
    `conversation_id` VARCHAR(96) NOT NULL,
    `seq` BIGINT NOT NULL,
    `client_msg_id` VARCHAR(64) NOT NULL,
    `sender_uid` VARCHAR(32) NOT NULL,
    `receiver_uid` VARCHAR(32) NULL,
    `msg_type` VARCHAR(16) NOT NULL,
    `content` TEXT NOT NULL,
    `created_at` BIGINT NOT NULL,
    PRIMARY KEY (`msg_id`),
    UNIQUE KEY `uk_conv_seq` (`conversation_id`, `seq`),
    UNIQUE KEY `uk_conv_sender_client_msg` (`conversation_id`, `sender_uid`, `client_msg_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `refresh_token` (
    `token_hash` VARCHAR(128) NOT NULL,
    `uid` VARCHAR(32) NOT NULL,
    `expires_at` BIGINT NOT NULL,
    `revoked` TINYINT(1) NOT NULL DEFAULT 0,
    `created_at` BIGINT NOT NULL,
    PRIMARY KEY (`token_hash`),
    KEY `idx_refresh_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `system_config` (
    `config_key` VARCHAR(64) NOT NULL,
    `config_value` TEXT NOT NULL,
    `updated_at` BIGINT NOT NULL,
    PRIMARY KEY (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `push_device` (
    `device_key` VARCHAR(64) NOT NULL,
    `uid` VARCHAR(32) NOT NULL,
    `platform` VARCHAR(16) NOT NULL,
    `provider` VARCHAR(16) NOT NULL,
    `token` VARCHAR(4096) NOT NULL,
    `apns_environment` VARCHAR(16) NULL,
    `app_version` VARCHAR(32) NULL,
    `locale` VARCHAR(32) NULL,
    `created_at` BIGINT NOT NULL,
    `updated_at` BIGINT NOT NULL,
    PRIMARY KEY (`device_key`),
    KEY `idx_push_device_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `push_settings` (
    `uid` VARCHAR(32) NOT NULL,
    `enabled` TINYINT(1) NOT NULL DEFAULT 1,
    `show_preview` TINYINT(1) NOT NULL DEFAULT 1,
    `sound` TINYINT(1) NOT NULL DEFAULT 1,
    `friend_request` TINYINT(1) NOT NULL DEFAULT 1,
    `muted_conversation_ids` TEXT NULL,
    `updated_at` BIGINT NOT NULL,
    PRIMARY KEY (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
