CREATE DATABASE IF NOT EXISTS passjava_member
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE passjava_member;
CREATE TABLE ums_user (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          username VARCHAR(50) NOT NULL,
                          password VARCHAR(100) NOT NULL,
                          nickname VARCHAR(50),
                          role VARCHAR(20) NOT NULL DEFAULT 'USER',
                          status TINYINT NOT NULL DEFAULT 1,
                          create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                          update_time DATETIME DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,
                          UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO ums_user
(id, username, password, nickname, role, status, create_time, update_time)
VALUES
    (1,
     'xiaoming',
     '$2a$10$sNMDB/lbSzV3oUmcPoXAhODK.o.kSZMJ7lS0AC33glllLQQxOU2Ga',
     NULL,
     'ADMIN',
     0,
     '2026-12-05 17:01:24',
     '2026-12-07 16:50:13'),
    (2,
     'xiaohong',
     '$2a$10$NyTC0hb.H0VkAg1P22oCHOHoIT95F4AutwamAwx/RwUwlcoitFDYy',
     NULL,
     'USER',
     0,
     '2026-12-05 17:01:44',
     '2026-12-05 17:01:44');
