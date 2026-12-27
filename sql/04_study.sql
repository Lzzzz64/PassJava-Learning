CREATE DATABASE IF NOT EXISTS passjava_study
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE passjava_study;

-- 学习浏览记录
CREATE TABLE sms_view_log (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              user_id BIGINT NOT NULL,
                              question_id BIGINT NOT NULL,
                              view_count INT NOT NULL DEFAULT 1,
                              last_view_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              UNIQUE KEY uk_user_question (user_id, question_id),
                              INDEX idx_user_time (user_id, last_view_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户收藏
CREATE TABLE sms_favorite (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              user_id BIGINT NOT NULL,
                              question_id BIGINT NOT NULL,
                              create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              UNIQUE KEY uk_user_question (user_id, question_id),
                              INDEX idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 错题本
CREATE TABLE sms_wrong_question (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    user_id BIGINT NOT NULL,
                                    question_id BIGINT NOT NULL,
                                    wrong_count INT NOT NULL DEFAULT 1,
                                    last_wrong_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    UNIQUE KEY uk_user_question (user_id, question_id),
                                    INDEX idx_user_time (user_id, last_wrong_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 每日学习统计
CREATE TABLE sms_daily_stat (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                user_id BIGINT NOT NULL,
                                study_date DATE NOT NULL,
                                view_count INT NOT NULL DEFAULT 0,
                                UNIQUE KEY uk_user_date (user_id, study_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 已处理事件
CREATE TABLE sms_processed_event (
                                     event_id VARCHAR(64) PRIMARY KEY,
                                     processed_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 尚未成功发布到 RabbitMQ 的业务事件
CREATE TABLE sms_event_outbox (
                                  event_id VARCHAR(64) PRIMARY KEY,

                                  user_id BIGINT NOT NULL,
                                  question_id BIGINT NOT NULL,
                                  occurred_at DATETIME NOT NULL,

                                  status TINYINT NOT NULL DEFAULT 0,
                                  retry_count INT NOT NULL DEFAULT 0,

                                  next_retry_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  locked_at DATETIME NULL,

                                  last_error VARCHAR(500),

                                  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                                      ON UPDATE CURRENT_TIMESTAMP,

                                  INDEX idx_status_retry (status, next_retry_at),
                                  INDEX idx_status_locked (status, locked_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户答题 AI 分析记录
CREATE TABLE sms_answer_record
(
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',

    user_id BIGINT NOT NULL COMMENT '用户ID',

    question_id BIGINT NOT NULL COMMENT '题目ID',

    question_source VARCHAR(20)
        NOT NULL DEFAULT 'BANK'
        COMMENT '题目来源：BANK公共题库，AI专项题库',

    user_answer TEXT NOT NULL COMMENT '用户答案',

    total_score INT NOT NULL COMMENT '综合得分',

    correctness_score INT NOT NULL COMMENT '正确性得分',

    completeness_score INT NOT NULL COMMENT '完整性得分',

    logic_score INT NOT NULL COMMENT '逻辑得分',

    expression_score INT NOT NULL COMMENT '表达得分',

    evaluation_result JSON NOT NULL COMMENT 'AI详细分析结果',

    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    INDEX idx_user_question (user_id, question_id),

    INDEX idx_user_create_time (user_id, create_time)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
    COMMENT='用户AI答题记录';

-- Java 专项练习题数据表，由ai创建
CREATE TABLE IF NOT EXISTS sms_generated_question
(
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    user_id BIGINT NOT NULL
        COMMENT '所属用户ID',

    title TEXT NOT NULL
        COMMENT 'AI生成题目',

    reference_answer TEXT NOT NULL
        COMMENT '参考答案',

    explanation TEXT NOT NULL
        COMMENT '题目解析',

    target_knowledge VARCHAR(200) NOT NULL
        COMMENT '目标知识点',

    difficulty VARCHAR(20) NOT NULL
        COMMENT '题目难度',

    knowledge_points JSON NOT NULL
        COMMENT '考察知识点',

    sources JSON NOT NULL
        COMMENT 'RAG知识来源',

    create_time DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    update_time DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_user_create_time
        (user_id, create_time),

    INDEX idx_user_knowledge
        (user_id, target_knowledge)

) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
    COMMENT = 'AI个性化专项练习题';


-- 用户AI额度配置表
CREATE TABLE sms_ai_user_quota (
                                   id BIGINT NOT NULL AUTO_INCREMENT,

                                   user_id BIGINT NOT NULL COMMENT '用户ID',

                                   score_limit INT NOT NULL DEFAULT 3
                                       COMMENT 'AI评分每日额度',

                                   profile_limit INT NOT NULL DEFAULT 1
                                       COMMENT 'AI画像每日额度',

                                   practice_limit INT NOT NULL DEFAULT 1
                                       COMMENT 'AI出题每日额度',

                                   advisor_limit INT NOT NULL DEFAULT 3
                                       COMMENT 'AI顾问每日额度',

                                   created_at DATETIME NOT NULL
                                       DEFAULT CURRENT_TIMESTAMP,

                                   updated_at DATETIME NOT NULL
                                       DEFAULT CURRENT_TIMESTAMP
                                       ON UPDATE CURRENT_TIMESTAMP,

                                   PRIMARY KEY (id),

                                   UNIQUE KEY uk_user_id (user_id)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    COMMENT='用户AI额度配置表';

-- 用户AI每日使用记录表
CREATE TABLE sms_ai_daily_usage (
                                    id BIGINT NOT NULL AUTO_INCREMENT,

                                    user_id BIGINT NOT NULL COMMENT '用户ID',

                                    usage_date DATE NOT NULL COMMENT '使用日期',

                                    score_count INT NOT NULL DEFAULT 0,

                                    profile_count INT NOT NULL DEFAULT 0,

                                    practice_count INT NOT NULL DEFAULT 0,

                                    advisor_count INT NOT NULL DEFAULT 0,

                                    created_at DATETIME NOT NULL
                                        DEFAULT CURRENT_TIMESTAMP,

                                    updated_at DATETIME NOT NULL
                                        DEFAULT CURRENT_TIMESTAMP
                                        ON UPDATE CURRENT_TIMESTAMP,

                                    PRIMARY KEY (id),

                                    UNIQUE KEY uk_user_date (user_id, usage_date),

                                    KEY idx_usage_date (usage_date)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    COMMENT='用户AI每日使用记录表';

-- 管理员AI额度重置日志表
CREATE TABLE IF NOT EXISTS sms_ai_quota_reset_log (

                                                      id BIGINT NOT NULL AUTO_INCREMENT
                                                          COMMENT '主键ID',

                                                      admin_id BIGINT NOT NULL
                                                          COMMENT '操作管理员ID',

                                                      operation_type VARCHAR(20) NOT NULL
                                                          COMMENT '操作类型：SINGLE、ALL',

                                                      target_user_id BIGINT DEFAULT NULL
                                                          COMMENT '目标用户ID，全局重置时为空',

                                                      usage_date DATE NOT NULL
                                                          COMMENT '重置的额度日期',

                                                      affected_rows INT NOT NULL DEFAULT 0
                                                          COMMENT '实际重置的记录数',

                                                      created_at DATETIME NOT NULL
                                                          DEFAULT CURRENT_TIMESTAMP
                                                          COMMENT '操作时间',

                                                      PRIMARY KEY (id),

                                                      KEY idx_admin_id (admin_id),

                                                      KEY idx_created_at (created_at)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
    COMMENT='管理员AI额度重置日志表';

-- 用户AI会话表
CREATE TABLE sms_ai_conversation (
                                     conversation_id CHAR(36) NOT NULL
                                         COMMENT '会话UUID',

                                     user_id BIGINT NOT NULL
                                         COMMENT '所属用户ID',

                                     title VARCHAR(100) NOT NULL DEFAULT '新会话'
                                         COMMENT '会话标题',

                                     last_message_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                                         COMMENT '最近会话活跃时间',

                                     deleted TINYINT NOT NULL DEFAULT 0
                                         COMMENT '是否删除：0正常，1删除',

                                     memory_cleanup_status TINYINT NOT NULL DEFAULT 0
                                         COMMENT '记忆清理状态：0未清理或待重试，1最近一次清理成功',

                                     memory_cleanup_retry_count INT NOT NULL DEFAULT 0
                                         COMMENT '记忆清理累计失败次数',

                                     next_memory_cleanup_time DATETIME NULL
                                         COMMENT '下次记忆清理或复查时间',

                                     create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                                         COMMENT '创建时间',

                                     update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                                         ON UPDATE CURRENT_TIMESTAMP
                                         COMMENT '更新时间',

                                     PRIMARY KEY (conversation_id),

                                     INDEX idx_user_conversation (
                                                                  user_id,
                                                                  deleted,
                                                                  last_message_time,
                                                                  conversation_id
                                         ),

                                     INDEX idx_memory_cleanup (
                                                               deleted,
                                                               next_memory_cleanup_time
                                         )

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    COMMENT='用户AI会话表';

-- 用户AI会话消息表
CREATE TABLE sms_ai_message (
                                id BIGINT NOT NULL AUTO_INCREMENT
                                    COMMENT '消息ID',

                                conversation_id CHAR(36) NOT NULL
                                    COMMENT '所属会话ID',

                                turn_id CHAR(36) NOT NULL
                                    COMMENT '对话轮次ID',

                                role VARCHAR(20) NOT NULL
                                    COMMENT '消息角色：USER、ASSISTANT',

                                content TEXT NOT NULL
                                    COMMENT '消息文本内容',

                                payload JSON NULL
                                    COMMENT '扩展结构化数据',

                                create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                                    COMMENT '创建时间',

                                PRIMARY KEY (id),

                                INDEX idx_conversation_message (
                                                                conversation_id,
                                                                id
                                    ),

                                UNIQUE KEY uk_turn_role (
                                                         conversation_id,
                                                         turn_id,
                                                         role
                                    ),

                                CONSTRAINT fk_ai_message_conversation
                                    FOREIGN KEY (conversation_id)
                                        REFERENCES sms_ai_conversation (conversation_id)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
    COMMENT='用户AI会话消息表';