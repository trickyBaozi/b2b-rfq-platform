-- ============================================================
-- B2B交易平台 - 询报价模块 数据库建表脚本
-- ============================================================

CREATE DATABASE IF NOT EXISTS trading_platform
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE trading_platform;

-- ============================================================
-- 1. 公司信息表
-- ============================================================
CREATE TABLE IF NOT EXISTS company_info (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '公司ID',
    company_name    VARCHAR(200)    NOT NULL                    COMMENT '公司全称',
    short_name      VARCHAR(100)                                COMMENT '公司简称',
    credit_code     VARCHAR(50)                                 COMMENT '统一社会信用代码',
    legal_person    VARCHAR(50)                                 COMMENT '法定代表人',
    contact_name    VARCHAR(50)                                 COMMENT '联系人姓名',
    contact_phone   VARCHAR(20)                                 COMMENT '联系人电话',
    contact_email   VARCHAR(100)                                COMMENT '联系人邮箱',
    province        VARCHAR(50)                                 COMMENT '省份',
    city            VARCHAR(50)                                 COMMENT '城市',
    district        VARCHAR(50)                                 COMMENT '区/县',
    detail_address  VARCHAR(255)                                COMMENT '详细地址',
    business_scope  TEXT                                        COMMENT '经营范围',
    status          TINYINT         DEFAULT 1                   COMMENT '状态: 0-禁用, 1-启用',
    created_time    DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    updated_time    DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         DEFAULT 0                   COMMENT '逻辑删除',
    INDEX idx_company_name (company_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='公司信息表';

-- ============================================================
-- 2. 系统用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '用户ID',
    username        VARCHAR(50)     NOT NULL UNIQUE             COMMENT '用户名(登录账号)',
    password        VARCHAR(255)    NOT NULL                    COMMENT '密码(BCrypt加密)',
    real_name       VARCHAR(50)                                 COMMENT '真实姓名',
    phone           VARCHAR(20)                                 COMMENT '手机号',
    email           VARCHAR(100)                                COMMENT '邮箱',
    user_type       VARCHAR(20)     NOT NULL                    COMMENT '用户类型: BUYER-需求方, SELLER-供应方',
    company_id      BIGINT          NOT NULL                    COMMENT '所属公司ID',
    avatar          VARCHAR(255)                                COMMENT '头像URL',
    status          TINYINT         DEFAULT 1                   COMMENT '状态: 0-禁用, 1-启用',
    last_login_time DATETIME                                    COMMENT '最后登录时间',
    created_time    DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    updated_time    DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         DEFAULT 0                   COMMENT '逻辑删除',
    INDEX idx_username (username),
    INDEX idx_company (company_id),
    INDEX idx_user_type (user_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';

-- ============================================================
-- 3. 商品信息表
-- ============================================================
CREATE TABLE IF NOT EXISTS product_info (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '商品ID',
    product_code    VARCHAR(50)     NOT NULL UNIQUE             COMMENT '商品编码',
    product_name    VARCHAR(200)    NOT NULL                    COMMENT '商品名称',
    category        VARCHAR(50)                                 COMMENT '商品分类',
    specification   VARCHAR(500)                                COMMENT '规格型号',
    unit            VARCHAR(20)     NOT NULL                    COMMENT '计量单位(吨/千克/升/件等)',
    brand           VARCHAR(100)                                COMMENT '品牌',
    origin          VARCHAR(100)                                COMMENT '产地',
    description     TEXT                                        COMMENT '商品描述',
    status          TINYINT         DEFAULT 1                   COMMENT '状态: 0-下架, 1-上架',
    created_time    DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    updated_time    DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         DEFAULT 0                   COMMENT '逻辑删除',
    INDEX idx_product_code (product_code),
    INDEX idx_product_name (product_name),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品信息表';

-- ============================================================
-- 4. 询价主表
-- ============================================================
CREATE TABLE IF NOT EXISTS rfq_request (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '询价单ID',
    rfq_no              VARCHAR(50)     NOT NULL UNIQUE             COMMENT '询价单编号',
    title               VARCHAR(500)    NOT NULL                    COMMENT '询价单标题',
    buyer_id            BIGINT          NOT NULL                    COMMENT '需求方用户ID',
    buyer_company_id    BIGINT          NOT NULL                    COMMENT '需求方公司ID',
    product_id          BIGINT          NOT NULL                    COMMENT '商品ID',
    quantity            DECIMAL(18,4)   NOT NULL                    COMMENT '数量',
    unit                VARCHAR(20)     NOT NULL                    COMMENT '单位',
    pricing_method      VARCHAR(30)     NOT NULL                    COMMENT '报价方式: FIXED_PRICE-固定价, PREMIUM_DISCOUNT-升贴水',
    reference_market    VARCHAR(100)                                COMMENT '参考盘(升贴水报价时必填)',
    settlement_method   VARCHAR(30)                                 COMMENT '结算方式',
    payment_method      VARCHAR(30)                                 COMMENT '付款方式',
    delivery_province   VARCHAR(50)                                 COMMENT '交货省份',
    delivery_city       VARCHAR(50)                                 COMMENT '交货城市',
    delivery_district   VARCHAR(50)                                 COMMENT '交货区/县',
    delivery_address    VARCHAR(255)                                COMMENT '交货详细地址',
    delivery_deadline   DATETIME                                    COMMENT '交货截止时间',
    valid_until         DATETIME                                    COMMENT '询价有效期',
    description         TEXT                                        COMMENT '询价说明/备注',
    cancel_reason       VARCHAR(500)                                COMMENT '取消原因',
    status              VARCHAR(30)     NOT NULL DEFAULT 'DRAFT'    COMMENT '状态',
    created_time        DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    updated_time        DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT         DEFAULT 0                   COMMENT '逻辑删除',
    INDEX idx_rfq_no (rfq_no),
    INDEX idx_buyer (buyer_id),
    INDEX idx_buyer_company (buyer_company_id),
    INDEX idx_product (product_id),
    INDEX idx_status_time (status, created_time),
    INDEX idx_rfq_valid_until (valid_until)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='询价主表';

-- ============================================================
-- 5. 询价收件方表
-- ============================================================
CREATE TABLE IF NOT EXISTS rfq_request_recipient (
    id                  BIGINT      PRIMARY KEY AUTO_INCREMENT  COMMENT '主键ID',
    rfq_id              BIGINT      NOT NULL                    COMMENT '询价单ID',
    supplier_id         BIGINT      NOT NULL                    COMMENT '供应商用户ID',
    supplier_company_id BIGINT      NOT NULL                    COMMENT '供应商公司ID',
    viewed              TINYINT     DEFAULT 0                   COMMENT '是否已查看: 0-未查看, 1-已查看',
    viewed_time         DATETIME                                COMMENT '查看时间',
    created_time        DATETIME    DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    UNIQUE KEY uk_rfq_supplier (rfq_id, supplier_id),
    INDEX idx_rfq (rfq_id),
    INDEX idx_supplier (supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='询价收件方表';

-- ============================================================
-- 6. 报价主表
-- ============================================================
CREATE TABLE IF NOT EXISTS rfq_quote (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '报价单ID',
    quote_no            VARCHAR(50)     NOT NULL UNIQUE             COMMENT '报价单编号',
    quote_type          VARCHAR(30)     NOT NULL                    COMMENT '报价类型: RFQ_RESPONSE, PROACTIVE',
    rfq_id              BIGINT                                      COMMENT '关联询价单ID(主动报价时可为空)',
    supplier_id         BIGINT          NOT NULL                    COMMENT '供应商用户ID',
    supplier_company_id BIGINT          NOT NULL                    COMMENT '供应商公司ID',
    buyer_id            BIGINT          NOT NULL                    COMMENT '需求方用户ID',
    buyer_company_id    BIGINT          NOT NULL                    COMMENT '需求方公司ID',
    product_id          BIGINT          NOT NULL                    COMMENT '商品ID',
    quantity            DECIMAL(18,4)   NOT NULL                    COMMENT '报价数量',
    unit                VARCHAR(20)     NOT NULL                    COMMENT '单位',
    unit_price          DECIMAL(18,4)   NOT NULL                    COMMENT '单价',
    total_price         DECIMAL(18,4)   NOT NULL                    COMMENT '总价',
    pricing_method      VARCHAR(30)     NOT NULL                    COMMENT '报价方式',
    premium_discount    DECIMAL(18,4)                               COMMENT '升贴水金额',
    reference_market    VARCHAR(100)                                COMMENT '参考盘',
    reference_price     DECIMAL(18,4)                               COMMENT '参考盘价格',
    settlement_method   VARCHAR(30)                                 COMMENT '结算方式',
    payment_method      VARCHAR(30)                                 COMMENT '付款方式',
    delivery_time       DATETIME                                    COMMENT '承诺交货时间',
    valid_until         DATETIME        NOT NULL                    COMMENT '报价有效期',
    description         TEXT                                        COMMENT '报价说明/备注',
    status              VARCHAR(30)     NOT NULL DEFAULT 'DRAFT'    COMMENT '状态',
    accept_time         DATETIME                                    COMMENT '接受时间',
    reject_time         DATETIME                                    COMMENT '拒绝时间',
    reject_reason       VARCHAR(500)                                COMMENT '拒绝原因',
    created_time        DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    updated_time        DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT         DEFAULT 0                   COMMENT '逻辑删除',
    INDEX idx_quote_no (quote_no),
    INDEX idx_rfq (rfq_id),
    INDEX idx_supplier (supplier_id),
    INDEX idx_buyer (buyer_id),
    INDEX idx_product (product_id),
    INDEX idx_status_time (status, created_time),
    INDEX idx_quote_type (quote_type),
    INDEX idx_quote_valid_until (valid_until)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='报价主表';

-- ============================================================
-- 7. 附件表
-- ============================================================
CREATE TABLE IF NOT EXISTS rfq_attachment (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '附件ID',
    business_type   VARCHAR(30)     NOT NULL                    COMMENT '业务类型: RFQ-询价附件, QUOTE-报价附件',
    business_id     BIGINT          NOT NULL                    COMMENT '关联业务ID',
    file_name       VARCHAR(255)    NOT NULL                    COMMENT '原始文件名',
    file_path       VARCHAR(500)    NOT NULL                    COMMENT '文件存储路径',
    file_size       BIGINT                                      COMMENT '文件大小(字节)',
    file_type       VARCHAR(50)                                 COMMENT '文件MIME类型',
    upload_user_id  BIGINT          NOT NULL                    COMMENT '上传人用户ID',
    upload_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '上传时间',
    INDEX idx_business (business_type, business_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='附件表';

-- ============================================================
-- 性能索引
-- ============================================================
CREATE INDEX IF NOT EXISTS idx_rfq_status_time ON rfq_request(status, created_time);
CREATE INDEX IF NOT EXISTS idx_quote_status_time ON rfq_quote(status, created_time);
CREATE INDEX IF NOT EXISTS idx_rfq_recipient_status ON rfq_request_recipient(rfq_id, viewed);
