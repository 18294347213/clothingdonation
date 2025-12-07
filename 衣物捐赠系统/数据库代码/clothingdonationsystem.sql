CREATE DATABASE clothingdonationsystem;
USE clothingdonationsystem;

-- 用户表
CREATE TABLE user (
    user_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    email VARCHAR(50) NOT NULL UNIQUE COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    address VARCHAR(200) COMMENT '地址'
);

-- 管理员表（简化为单记录）
CREATE TABLE admin (
    admin_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码'
);

-- 捐赠记录表
CREATE TABLE donation_record (
    record_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '捐赠记录ID',
    user_id INT NOT NULL COMMENT '用户ID',
    type ENUM('NEW', 'ALMOST_NEW', 'LIGHTLY_USED', 'NORMALLY_USED', 'NOTICEABLY_WORN') NOT NULL COMMENT '衣物新旧程度',
    quantity INT NOT NULL COMMENT '数量',
    status ENUM('PENDING', 'RECEIVED', 'REJECTED', 'ASSIGNED') DEFAULT 'PENDING' COMMENT '状态',
	pickup_time DATETIME COMMENT '取件时间',
    pickup_address VARCHAR(200) COMMENT '取件地址',
    contact_name VARCHAR(50) COMMENT '联系人姓名',
    contact_phone VARCHAR(20) COMMENT '联系人电话',
    notes TEXT COMMENT '备注',
    FOREIGN KEY (user_id) REFERENCES user(user_id) ON DELETE CASCADE
);

-- 合作伙伴表
CREATE TABLE partner (
    partner_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '合作伙伴ID',
    partner_name VARCHAR(100) NOT NULL UNIQUE COMMENT '合作伙伴名称',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    contact_phone VARCHAR(20) NOT NULL COMMENT '联系人电话',
    address VARCHAR(200) NOT NULL COMMENT '地址'
);

CREATE TABLE allocation_record (
    allocation_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '分配记录ID',
    record_id INT NOT NULL UNIQUE COMMENT '捐赠记录ID',
    partner_id INT NOT NULL COMMENT '合作伙伴ID',
    partner_name VARCHAR(100) NOT NULL COMMENT '合作伙伴名称',
    quantity INT NOT NULL COMMENT '衣物数量',
    type ENUM('NEW', 'ALMOST_NEW', 'LIGHTLY_USED', 'NORMALLY_USED', 'NOTICEABLY_WORN') NOT NULL COMMENT '衣物新旧程度',
    FOREIGN KEY (record_id) REFERENCES donation_record(record_id) ON DELETE CASCADE,
    FOREIGN KEY (partner_id) REFERENCES partner(partner_id)
);


CREATE TABLE success_story (
    story_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '案例ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    image_path1 VARCHAR(255) COMMENT '案例图片路径',
    image_path2 VARCHAR(255) COMMENT '案例图片路径',
    image_path3 VARCHAR(255) COMMENT '案例图片路径',
    content TEXT NOT NULL COMMENT '内容',
    address VARCHAR(200) COMMENT '地址',
    story_time DATETIME COMMENT '日期',
    people_helped INT DEFAULT 0 COMMENT '帮助人数',
    quantity INT DEFAULT 0 COMMENT '衣物数量'
);

-- 插入管理员数据（单管理员）
INSERT INTO admin (admin_id,username, password) VALUES
(1,'admin', 'admin');

-- 插入合作伙伴数据（3个示例合作伙伴）
INSERT INTO partner (partner_id, partner_name, contact_name, contact_phone, address) VALUES
(1,'爱心社区中心', '张先生', '13600136001', '北京市海淀区'),
(2,'绿色环保协会', '李先生', '13500135002', '上海市静安区'),
(3,'希望小学', '王女士', '13400134003', '广州市越秀区');


