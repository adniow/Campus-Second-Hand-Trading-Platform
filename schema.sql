-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_secondhand_platform
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE campus_secondhand_platform;

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20) UNIQUE NOT NULL COMMENT '学号',
    email VARCHAR(100) UNIQUE NOT NULL COMMENT '校园邮箱',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机号',
    real_name VARCHAR(50) COMMENT '真实姓名',
    student_card_url VARCHAR(255) COMMENT '学生证照片URL',
    verification_status TINYINT DEFAULT 0 COMMENT '实名认证状态：0-未认证，1-待审核，2-已通过，3-已拒绝',
    verification_reject_reason VARCHAR(255) COMMENT '认证拒绝原因',
    status TINYINT DEFAULT 1 COMMENT '账号状态：0-禁用，1-正常',
    violation_count INT DEFAULT 0 COMMENT '违规次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_id(student_id),
    INDEX idx_email(email),
    INDEX idx_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 管理员表
CREATE TABLE admins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    avatar VARCHAR(255),
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 商品分类表
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示一级分类',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent_id(parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL COMMENT '商品标题',
    description TEXT COMMENT '商品描述',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    original_price DECIMAL(10,2) COMMENT '原价',
    condition_type TINYINT NOT NULL COMMENT '新旧程度：1-全新，2-几乎全新，3-轻微使用痕迹，4-明显使用痕迹',
    images JSON COMMENT '商品图片URL数组',
    seller_id BIGINT NOT NULL COMMENT '卖家ID',
    status TINYINT DEFAULT 0 COMMENT '商品状态：0-待审核，1-已上架，2-已售出，3-已下架，4-审核拒绝',
    reject_reason VARCHAR(255) COMMENT '审核拒绝原因',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    like_count INT DEFAULT 0 COMMENT '收藏数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category_id(category_id),
    INDEX idx_seller_id(seller_id),
    INDEX idx_status(status),
    INDEX idx_created_at(created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 商品收藏表
CREATE TABLE product_favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_product(user_id, product_id),
    INDEX idx_user_id(user_id),
    INDEX idx_product_id(product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏表';

-- 订单表
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) UNIQUE NOT NULL COMMENT '订单号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    buyer_id BIGINT NOT NULL COMMENT '买家ID',
    seller_id BIGINT NOT NULL COMMENT '卖家ID',
    price DECIMAL(10,2) NOT NULL COMMENT '成交价',
    quantity INT DEFAULT 1 COMMENT '数量',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    status TINYINT DEFAULT 0 COMMENT '订单状态：0-待付款，1-待确认，2-待收货，3-已完成，4-已取消',
    payment_method VARCHAR(20) COMMENT '支付方式',
    delivery_method TINYINT DEFAULT 1 COMMENT '交付方式：1-自提，2-邮寄',
    address TEXT COMMENT '收货地址',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    remark VARCHAR(255) COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_no(order_no),
    INDEX idx_product_id(product_id),
    INDEX idx_buyer_id(buyer_id),
    INDEX idx_seller_id(seller_id),
    INDEX idx_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';


-- 聊天消息表
CREATE TABLE chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(100) NOT NULL COMMENT '会话ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    product_id BIGINT COMMENT '关联商品ID',
    message_type TINYINT DEFAULT 1 COMMENT '消息类型：1-文本，2-图片',
    content TEXT NOT NULL COMMENT '消息内容',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_session_id(session_id),
    INDEX idx_sender_id(sender_id),
    INDEX idx_receiver_id(receiver_id),
    INDEX idx_product_id(product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- 评价表
CREATE TABLE evaluations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    buyer_id BIGINT NOT NULL COMMENT '买家ID',
    seller_id BIGINT NOT NULL COMMENT '卖家ID',
    rating TINYINT NOT NULL COMMENT '评分：1-5星',
    content TEXT COMMENT '评价内容',
    images JSON COMMENT '评价图片',
    is_anonymous TINYINT DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id(order_id),
    INDEX idx_product_id(product_id),
    INDEX idx_buyer_id(buyer_id),
    INDEX idx_seller_id(seller_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- 举报表
CREATE TABLE reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL COMMENT '举报人ID',
    target_type TINYINT NOT NULL COMMENT '举报对象类型：1-商品，2-用户',
    target_id BIGINT NOT NULL COMMENT '举报对象ID',
    reason VARCHAR(255) NOT NULL COMMENT '举报原因',
    description TEXT COMMENT '详细描述',
    evidence_images JSON COMMENT '证据图片',
    status TINYINT DEFAULT 0 COMMENT '处理状态：0-待处理，1-已处理，2-已驳回',
    handler_id BIGINT COMMENT '处理人ID',
    handle_result VARCHAR(255) COMMENT '处理结果',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_reporter_id(reporter_id),
    INDEX idx_target_type_id(target_type, target_id),
    INDEX idx_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报表';

-- 轮播图表
CREATE TABLE carousels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL COMMENT '标题',
    image_url VARCHAR(255) NOT NULL COMMENT '图片URL',
    link_url VARCHAR(255) COMMENT '链接URL',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 系统配置表
CREATE TABLE system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) UNIQUE NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    description VARCHAR(255) COMMENT '描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 插入初始化数据
-- 管理员账户
INSERT INTO admins (username, password, nickname, email) VALUES
('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '系统管理员', 'admin@campus.edu.cn');

-- 商品分类
INSERT INTO categories (name, parent_id, sort_order) VALUES
('数码产品', 0, 1),
('手机', 1, 1),
('电脑', 1, 2),
('平板', 1, 3),
('相机', 1, 4),
('图书教材', 0, 2),
('专业教材', 6, 1),
('考试资料', 6, 2),
('文学小说', 6, 3),
('生活日用', 0, 3),
('衣物鞋包', 10, 1),
('洗护用品', 10, 2),
('家居用品', 10, 3),
('运动户外', 0, 4),
('运动器材', 14, 1),
('户外装备', 14, 2),
('服装配饰', 0, 5),
('男装', 17, 1),
('女装', 17, 2),
('鞋靴', 17, 3),
('箱包', 17, 4),
('其他', 0, 6);

-- 系统配置
INSERT INTO system_config (config_key, config_value, description) VALUES
('site_name', '校园二手交易平台', '网站名称'),
('site_description', '安全可靠的校园二手交易平台', '网站描述'),
('contact_email', 'contact@campus.edu.cn', '联系邮箱'),
('max_violation_count', '3', '最大违规次数'),
('product_expire_days', '30', '商品自动下架天数'),
('order_expire_hours', '24', '订单自动取消小时数');

-- 轮播图
INSERT INTO carousels (title, image_url, link_url, sort_order) VALUES
('欢迎来到校园二手交易平台', '/images/banner1.jpg', '/', 1),
('安全交易，诚信买卖', '/images/banner2.jpg', '/about', 2),
('学生认证，品质保证', '/images/banner3.jpg', '/auth', 3);