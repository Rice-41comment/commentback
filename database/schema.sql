CREATE DATABASE IF NOT EXISTS aftersales_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE aftersales_db;

-- ========== 客户表 ==========
DROP TABLE IF EXISTS customer;
CREATE TABLE customer (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL COMMENT '客户名称/公司名',
    contact_name VARCHAR(50)  DEFAULT NULL COMMENT '联系人',
    phone        VARCHAR(20)  NOT NULL,
    email        VARCHAR(100) DEFAULT NULL,
    address      VARCHAR(300) DEFAULT NULL,
    level        VARCHAR(20)  DEFAULT 'NORMAL' COMMENT 'VIP / NORMAL / LOW',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='客户表';

-- ========== 工程师表 ==========
DROP TABLE IF EXISTS engineer;
CREATE TABLE engineer (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(50) NOT NULL,
    phone      VARCHAR(20) NOT NULL,
    region     VARCHAR(100) DEFAULT NULL COMMENT '负责区域',
    skills     VARCHAR(500) DEFAULT NULL COMMENT '技能标签,逗号分隔',
    status     VARCHAR(20)  DEFAULT 'IDLE' COMMENT 'IDLE / BUSY / OFF',
    workload   INT          DEFAULT 0 COMMENT '当前工单数量',
    created_at DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='工程师表';

-- ========== 产品表 ==========
DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(200) NOT NULL,
    model       VARCHAR(100) DEFAULT NULL,
    category    VARCHAR(50)  DEFAULT NULL COMMENT '产品分类',
    price       DECIMAL(12,2) DEFAULT NULL,
    serial_no   VARCHAR(100) NOT NULL COMMENT '序列号',
    customer_id BIGINT       DEFAULT NULL COMMENT '所属客户',
    status      VARCHAR(20)  DEFAULT 'ON_SALE',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_serial_no (serial_no)
) ENGINE=InnoDB COMMENT='产品表';

-- ========== 服务请求表 ==========
DROP TABLE IF EXISTS service_request;
CREATE TABLE service_request (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_no    VARCHAR(50)  NOT NULL UNIQUE COMMENT '请求单号 SR-yyyyMMddHHmmss',
    customer_id   BIGINT       NOT NULL,
    product_id    BIGINT       DEFAULT NULL,
    serial_no     VARCHAR(100) DEFAULT NULL,
    service_type  VARCHAR(30)  NOT NULL COMMENT 'REPAIR/MAINTENANCE/INSTALL/COMPLAINT',
    description   TEXT,
    urgency       VARCHAR(20)  DEFAULT 'MEDIUM' COMMENT 'LOW/MEDIUM/HIGH/URGENT',
    status        VARCHAR(30)  DEFAULT 'PENDING',
    engineer_id   BIGINT       DEFAULT NULL,
    contact_name  VARCHAR(50)  DEFAULT NULL,
    contact_phone VARCHAR(20)  DEFAULT NULL,
    assigned_at   DATETIME     DEFAULT NULL,
    closed_at     DATETIME     DEFAULT NULL,
    created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_status (status),
    KEY idx_customer_id (customer_id),
    KEY idx_engineer_id (engineer_id)
) ENGINE=InnoDB COMMENT='服务请求表';

-- ========== 工单表 ==========
DROP TABLE IF EXISTS work_order;
CREATE TABLE work_order (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no      VARCHAR(50)  NOT NULL UNIQUE COMMENT '工单号 WO-yyyyMMddHHmmss',
    request_id    BIGINT       NOT NULL,
    engineer_id   BIGINT       NOT NULL,
    service_type  VARCHAR(30)  DEFAULT NULL,
    plan_visit_at DATETIME     DEFAULT NULL COMMENT '计划上门时间',
    started_at    DATETIME     DEFAULT NULL COMMENT '实际开始时间',
    completed_at  DATETIME     DEFAULT NULL COMMENT '完成时间',
    total_cost    DECIMAL(12,2) DEFAULT NULL,
    status        VARCHAR(30)  DEFAULT 'PENDING',
    solution      TEXT COMMENT '解决方案',
    remark        VARCHAR(500) DEFAULT NULL,
    created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    KEY idx_request_id (request_id),
    KEY idx_engineer_id (engineer_id),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='工单表';

-- ========== 知识库文章表 ==========
DROP TABLE IF EXISTS knowledge_article;
CREATE TABLE knowledge_article (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(200) NOT NULL,
    type           VARCHAR(20)  DEFAULT 'SOLUTION' COMMENT 'SOLUTION / CASE',
    category       VARCHAR(50)  DEFAULT NULL,
    content        TEXT,
    tags           VARCHAR(500) DEFAULT NULL,
    request_id     BIGINT       DEFAULT NULL,
    author_id      BIGINT       DEFAULT NULL,
    favorite_count INT          DEFAULT 0,
    status         VARCHAR(20)  DEFAULT 'PUBLISHED',
    created_at     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_category (category),
    KEY idx_type (type)
) ENGINE=InnoDB COMMENT='知识库文章表';