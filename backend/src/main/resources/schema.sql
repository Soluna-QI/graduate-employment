-- =====================================================
-- Graduate Employment Management System - Database Initialization Script (with Seed Data)
-- MySQL 8.0+
-- Created: 2025-03-08
-- =====================================================

-- Create database
CREATE DATABASE IF NOT EXISTS employment_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE employment_system;

-- =====================================================
-- Create tables
-- =====================================================

-- -----------------------------------------------------
-- 1. Students table
-- -----------------------------------------------------
DROP TABLE IF EXISTS students;

CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id VARCHAR(50) UNIQUE NOT NULL COMMENT '学号',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    major VARCHAR(100) COMMENT '专业',
    grade VARCHAR(20) COMMENT '年级',
    `class` VARCHAR(50) COMMENT '班级',
    college VARCHAR(100) COMMENT '学院',
    college_id INT COMMENT '学院ID',
    resume TEXT COMMENT '简历',
    avatar VARCHAR(255) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态 1:未就业 2:已就业 3:考研 4:其他',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_email (email),
    INDEX idx_major (major),
    INDEX idx_status (status),
    INDEX idx_college (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- -----------------------------------------------------
-- 2. Companies table
-- -----------------------------------------------------
DROP TABLE IF EXISTS companies;

CREATE TABLE IF NOT EXISTS companies (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    company_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    username VARCHAR(100) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    contact_person VARCHAR(100) COMMENT '联系人',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(255) COMMENT '地址',
    description TEXT COMMENT '企业简介',
    logo VARCHAR(255) COMMENT '企业logo',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 2:禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status),
    INDEX idx_company_name (company_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业表';

-- -----------------------------------------------------
-- 3. Positions table
-- -----------------------------------------------------
DROP TABLE IF EXISTS positions;

CREATE TABLE IF NOT EXISTS positions (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    company_id INT NOT NULL COMMENT '企业ID',
    position_name VARCHAR(200) NOT NULL COMMENT '职位名称',
    job_type VARCHAR(50) COMMENT '全职/实习/兼职',
    salary_min DECIMAL(10,2) COMMENT '最低薪资',
    salary_max DECIMAL(10,2) COMMENT '最高薪资',
    location VARCHAR(100) COMMENT '工作地点',
    requirements TEXT COMMENT '职位要求',
    description TEXT COMMENT '职位描述',
    recruit_num INT DEFAULT 1 COMMENT '招聘人数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:招聘中 2:已关闭',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_company_id (company_id),
    INDEX idx_position_name (position_name),
    INDEX idx_location (location),
    INDEX idx_status (status),
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='职位表';

-- -----------------------------------------------------
-- 4. Applications table
-- -----------------------------------------------------
DROP TABLE IF EXISTS applications;

CREATE TABLE IF NOT EXISTS applications (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id INT NOT NULL COMMENT '学生ID',
    position_id INT NOT NULL COMMENT '职位ID',
    company_id INT NOT NULL COMMENT '企业ID',
    status TINYINT DEFAULT 1 COMMENT '状态 1:待处理 2:已查看 3:面试邀请 4:面试已接受 5:已录用 6:已拒绝',
    resume TEXT COMMENT '简历',
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '投递时间',
    INDEX idx_student_id (student_id),
    INDEX idx_position_id (position_id),
    INDEX idx_company_id (company_id),
    INDEX idx_status (status),
    INDEX idx_apply_time (apply_time),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (position_id) REFERENCES positions(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投递记录表';

-- -----------------------------------------------------
-- 5. Interviews table
-- -----------------------------------------------------
DROP TABLE IF EXISTS interviews;

CREATE TABLE IF NOT EXISTS interviews (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    application_id INT NOT NULL COMMENT '投递记录ID',
    student_id INT NOT NULL COMMENT '学生ID',
    position_id INT NOT NULL COMMENT '职位ID',
    company_id INT NOT NULL COMMENT '企业ID',
    interview_time DATETIME NOT NULL COMMENT '面试时间',
    location VARCHAR(255) COMMENT '面试地点',
    status TINYINT DEFAULT 1 COMMENT '状态 1:待面试 2:已面试 3:已通过 4:未通过',
    note TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_application_id (application_id),
    INDEX idx_student_id (student_id),
    INDEX idx_position_id (position_id),
    INDEX idx_company_id (company_id),
    INDEX idx_interview_time (interview_time),
    INDEX idx_status (status),
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (position_id) REFERENCES positions(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试记录表';

-- -----------------------------------------------------
-- 6. Employment records table
-- -----------------------------------------------------
DROP TABLE IF EXISTS employment_records;

CREATE TABLE IF NOT EXISTS employment_records (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id INT NOT NULL COMMENT '学生ID',
    student_name VARCHAR(100) COMMENT '学生姓名',
    company_id INT NOT NULL COMMENT '企业ID',
    company_name VARCHAR(200) COMMENT '企业名称',
    position_id INT NOT NULL COMMENT '职位ID',
    position_name VARCHAR(200) COMMENT '职位名称',
    employment_status TINYINT DEFAULT 1 COMMENT '就业状态 1:已签约 2:已入职 3:已离职',
    sign_date TIMESTAMP NULL COMMENT '签约时间',
    start_date TIMESTAMP NULL COMMENT '入职时间',
    end_date TIMESTAMP NULL COMMENT '离职时间',
    salary DECIMAL(10,2) COMMENT '薪资',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_company_id (company_id),
    INDEX idx_position_id (position_id),
    INDEX idx_sign_date (sign_date),
    INDEX idx_employment_status (employment_status),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (position_id) REFERENCES positions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='就业记录表';

-- -----------------------------------------------------
-- 7. Employment info table
-- -----------------------------------------------------
DROP TABLE IF EXISTS employment_info;

CREATE TABLE IF NOT EXISTS employment_info (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    info_type VARCHAR(50) COMMENT '信息类型',
    content TEXT COMMENT '内容',
    cover_image VARCHAR(255) COMMENT '封面图',
    author_name VARCHAR(20) COMMENT '作者姓名',
    author_type VARCHAR(20) COMMENT '作者类型 admin/teacher',
    author_id INT NOT NULL COMMENT '作者ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_info_type (info_type),
    INDEX idx_author_type (author_type),
    INDEX idx_author_id (author_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='就业信息表';

-- -----------------------------------------------------
-- 8. Career guidance table
-- -----------------------------------------------------
DROP TABLE IF EXISTS guidance;

CREATE TABLE IF NOT EXISTS guidance (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category VARCHAR(50) COMMENT '分类',
    content TEXT COMMENT '内容',
    cover_image VARCHAR(255) COMMENT '封面图',
    author_name VARCHAR(20) COMMENT '作者姓名',
    author_id INT NOT NULL COMMENT '作者ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_author_id (author_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指导信息表';

-- -----------------------------------------------------
-- 9. Announcements table
-- -----------------------------------------------------
DROP TABLE IF EXISTS announcements;

CREATE TABLE IF NOT EXISTS announcements (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category VARCHAR(50) COMMENT '分类',
    content TEXT COMMENT '内容',
    cover_image VARCHAR(255) COMMENT '封面图',
    author_name VARCHAR(20) COMMENT '作者姓名',
    author_id INT NOT NULL COMMENT '作者ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_author_id (author_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- -----------------------------------------------------
-- 10. Messages table
-- -----------------------------------------------------
DROP TABLE IF EXISTS messages;

CREATE TABLE IF NOT EXISTS messages (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id INT NOT NULL COMMENT '用户ID',
    user_type VARCHAR(20) COMMENT '用户类型',
    content TEXT COMMENT '内容',
    reply TEXT COMMENT '回复',
    reply_time TIMESTAMP NULL COMMENT '回复时间',
    status TINYINT DEFAULT 1 COMMENT '状态 1:未回复 2:已回复',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_user_type (user_type),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='留言表';

-- -----------------------------------------------------
-- 11. Job fairs table
-- -----------------------------------------------------
DROP TABLE IF EXISTS job_fairs;

CREATE TABLE IF NOT EXISTS job_fairs (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    description TEXT COMMENT '描述',
    location VARCHAR(255) COMMENT '地点',
    fair_time TIMESTAMP NULL COMMENT '举办时间',
    organizer VARCHAR(100) COMMENT '主办方',
    companies TEXT COMMENT '参与企业（JSON格式）',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_fair_time (fair_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='招聘会表';

-- -----------------------------------------------------
-- 12. Favorites table
-- -----------------------------------------------------
DROP TABLE IF EXISTS favorites;

CREATE TABLE IF NOT EXISTS favorites (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id INT NOT NULL COMMENT '用户ID',
    user_type VARCHAR(20) COMMENT '用户类型',
    target_type VARCHAR(20) COMMENT '收藏类型',
    target_id INT NOT NULL COMMENT '收藏目标ID',
    title VARCHAR(200) COMMENT '标题',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user (user_id, user_type),
    INDEX idx_target (target_type, target_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- -----------------------------------------------------
-- 13. Admins table
-- -----------------------------------------------------
DROP TABLE IF EXISTS admins;

CREATE TABLE IF NOT EXISTS admins (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(100) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(100) COMMENT '姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- -----------------------------------------------------
-- 14. Teachers table
-- -----------------------------------------------------
DROP TABLE IF EXISTS teachers;

CREATE TABLE IF NOT EXISTS teachers (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(100) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(100) COMMENT '姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    college VARCHAR(100) COMMENT '学院',
    title VARCHAR(50) COMMENT '职称',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_college (college)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师表';

-- -----------------------------------------------------
-- 15. Colleges table
-- -----------------------------------------------------
DROP TABLE IF EXISTS colleges;

CREATE TABLE IF NOT EXISTS colleges (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '学院名称',
    code VARCHAR(20) COMMENT '学院代码',
    description TEXT COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学院表';

-- -----------------------------------------------------
-- 16. Majors table
-- -----------------------------------------------------
DROP TABLE IF EXISTS majors;

CREATE TABLE IF NOT EXISTS majors (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '专业名称',
    code VARCHAR(20) COMMENT '专业代码',
    college_id INT COMMENT '学院ID',
    description TEXT COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_code (code),
    INDEX idx_college_id (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专业表';

-- -----------------------------------------------------
-- 17. Classes table
-- -----------------------------------------------------
DROP TABLE IF EXISTS classes;

CREATE TABLE IF NOT EXISTS classes (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '班级名称',
    major_id INT COMMENT '专业ID',
    college_id INT COMMENT '学院ID',
    grade VARCHAR(20) COMMENT '年级',
    student_count INT DEFAULT 0 COMMENT '学生人数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_grade (grade),
    INDEX idx_major_id (major_id),
    INDEX idx_college_id (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级表';

-- -----------------------------------------------------
-- 18. Community posts table
-- -----------------------------------------------------
DROP TABLE IF EXISTS posts;

CREATE TABLE IF NOT EXISTS posts (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    user_id INT NOT NULL COMMENT '用户ID',
    user_type VARCHAR(20) COMMENT '用户类型',
    post_type VARCHAR(20) COMMENT '帖子类型',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_user_type (user_type),
    INDEX idx_post_type (post_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子表';

-- -----------------------------------------------------
-- 19. Interview feedback table
-- -----------------------------------------------------
DROP TABLE IF EXISTS interview_feedback;

CREATE TABLE IF NOT EXISTS interview_feedback (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    application_id INT NOT NULL COMMENT '投递记录ID',
    student_id INT NOT NULL COMMENT '学生ID',
    position_id INT NOT NULL COMMENT '职位ID',
    company_id INT NOT NULL COMMENT '企业ID',
    feedback_content TEXT COMMENT '反馈内容',
    rating INT COMMENT '评分 1-5分',
    feedback_time TIMESTAMP NULL COMMENT '反馈时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_application_id (application_id),
    INDEX idx_student_id (student_id),
    INDEX idx_company_id (company_id),
    INDEX idx_feedback_time (feedback_time),
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (position_id) REFERENCES positions(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试反馈表';

-- -----------------------------------------------------
-- 20. System logs table
-- -----------------------------------------------------
DROP TABLE IF EXISTS system_logs;

CREATE TABLE IF NOT EXISTS system_logs (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id INT COMMENT '用户ID',
    user_type VARCHAR(20) COMMENT '用户类型',
    action VARCHAR(100) COMMENT '操作类型',
    description TEXT COMMENT '操作描述',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent TEXT COMMENT '用户代理',
    status TINYINT DEFAULT 1 COMMENT '状态 1:成功 0:失败',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_user_type (user_type),
    INDEX idx_action (action),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统日志表';

-- =====================================================
-- Insert initial seed data
-- =====================================================

-- Clear seed data (development only)
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE system_logs;
TRUNCATE TABLE interview_feedback;
TRUNCATE TABLE posts;
TRUNCATE TABLE classes;
TRUNCATE TABLE majors;
TRUNCATE TABLE colleges;
TRUNCATE TABLE teachers;
TRUNCATE TABLE admins;
TRUNCATE TABLE favorites;
TRUNCATE TABLE job_fairs;
TRUNCATE TABLE messages;
TRUNCATE TABLE announcements;
TRUNCATE TABLE guidance;
TRUNCATE TABLE employment_info;
TRUNCATE TABLE employment_records;
TRUNCATE TABLE interviews;
TRUNCATE TABLE applications;
TRUNCATE TABLE positions;
TRUNCATE TABLE companies;
TRUNCATE TABLE students;

SET FOREIGN_KEY_CHECKS = 1;

-- -----------------------------------------------------
-- 1. Seed college records
-- -----------------------------------------------------
INSERT INTO colleges (name, code, description, status) VALUES
('信息学院', 'INFO', '计算机科学与技术、软件工程等相关专业', 1),
('商学院', 'BUS', '工商管理、市场营销、财务管理等相关专业', 1),
('工学院', 'ENG', '机械工程、电气工程等相关专业', 1),
('文学院', 'ARTS', '汉语言文学、新闻传播等相关专业', 1);

-- -----------------------------------------------------
-- 2. Seed major records
-- -----------------------------------------------------
INSERT INTO majors (name, code, college_id, description, status) VALUES
('计算机科学与技术', 'CS', 1, '计算机科学与技术专业', 1),
('软件工程', 'SE', 1, '软件工程专业', 1),
('数据科学', 'DS', 1, '数据科学与大数据技术专业', 1),
('人工智能', 'AI', 1, '人工智能专业', 1),
('工商管理', 'BA', 2, '工商管理专业', 1),
('市场营销', 'MK', 2, '市场营销专业', 1),
('机械工程', 'ME', 3, '机械工程专业', 1),
('电气工程', 'EE', 3, '电气工程专业', 1),
('汉语言文学', 'CL', 4, '汉语言文学专业', 1);

-- -----------------------------------------------------
-- 3. Seed class records
-- -----------------------------------------------------
INSERT INTO classes (name, major_id, college_id, grade, student_count, status) VALUES
('计科1班', 1, 1, '2024级', 35, 1),
('计科2班', 1, 1, '2024级', 32, 1),
('软工1班', 2, 1, '2024级', 30, 1),
('数据科学1班', 3, 1, '2024级', 28, 1),
('人工智能1班', 4, 1, '2024级', 25, 1),
('工管1班', 5, 2, '2024级', 30, 1);

-- -----------------------------------------------------
-- 4. Seed admin records
-- -----------------------------------------------------
INSERT INTO admins (username, password, name, email, phone, status) VALUES
('admin', 'admin123', '系统管理员', 'admin@school.edu', '010-12345678', 1);

-- -----------------------------------------------------
-- 5. Seed teacher records
-- -----------------------------------------------------
INSERT INTO teachers (username, password, name, email, phone, college, title, status) VALUES
('teacher1', 'teacher123', '王教授', 'wang@school.edu', '010-12345679', '信息学院', '教授', 1),
('teacher2', 'teacher123', '李副教授', 'li@school.edu', '010-12345680', '信息学院', '副教授', 1),
('teacher3', 'teacher123', '张讲师', 'zhang@school.edu', '010-12345681', '商学院', '讲师', 1);

-- -----------------------------------------------------
-- 6. Seed student records
-- -----------------------------------------------------
INSERT INTO students (student_id, name, password, gender, phone, email, major, grade, `class`, college, college_id, status) VALUES
('2024001', '张三', '123456', '男', '13800138000', 'zhangsan@example.com', '计算机科学与技术', '2024级', '计科1班', '信息学院', 1, 1),
('2024002', '李四', '123456', '女', '13800138001', 'lisi@example.com', '软件工程', '2024级', '软工1班', '信息学院', 1, 1),
('2024003', '王五', '123456', '男', '13800138002', 'wangwu@example.com', '数据科学', '2024级', '数据科学1班', '信息学院', 1, 2),
('2024004', '赵六', '123456', '女', '13800138003', 'zhaoliu@example.com', '人工智能', '2024级', '人工智能1班', '信息学院', 1, 1),
('2024005', '钱七', '123456', '男', '13800138004', 'qianqi@example.com', '工商管理', '2024级', '工管1班', '商学院', 2, 1),
('2024006', '孙八', '123456', '女', '13800138005', 'sunba@example.com', '市场营销', '2024级', '工管1班', '商学院', 2, 1);

-- -----------------------------------------------------
-- 7. Seed company records
-- -----------------------------------------------------
INSERT INTO companies (company_name, username, password, contact_person, phone, email, address, description, status) VALUES
('阿里巴巴', 'alibaba', '123456', '张经理', '0571-88888888', 'hr@alibaba.com', '杭州市余杭区', '阿里巴巴集团控股有限公司是全球领先的电子商务企业，业务覆盖电商、云计算、数字媒体等。', 1),
('腾讯科技', 'tencent', '123456', '李总监', '0755-88888888', 'hr@tencent.com', '深圳市南山区', '深圳市腾讯计算机系统有限公司是中国领先的互联网企业，业务涵盖社交、游戏、金融等。', 1),
('字节跳动', 'bytedance', '123456', '王经理', '010-88888888', 'hr@bytedance.com', '北京市海淀区', '字节跳动是全球领先的互联网科技企业，旗下拥有抖音、今日头条等知名产品。', 1),
('华为技术', 'huawei', '123456', '赵总监', '0755-28788888', 'hr@huawei.com', '深圳市龙岗区', '华为是全球领先的ICT基础设施和智能终端提供商。', 1),
('百度', 'baidu', '123456', '孙经理', '010-59928888', 'hr@baidu.com', '北京市海淀区', '百度是全球最大的中文搜索引擎公司，业务涵盖AI、云计算等领域。', 1);

-- -----------------------------------------------------
-- 8. Seed position records
-- -----------------------------------------------------
INSERT INTO positions (company_id, position_name, job_type, salary_min, salary_max, location, requirements, description, recruit_num, status) VALUES
-- Alibaba positions
(1, '前端开发工程师', '全职', 15000.00, 25000.00, '杭州', '本科及以上，熟悉Vue/React框架，有3年以上前端开发经验', '负责公司Web前端开发工作，参与产品需求分析和技术方案设计。', 5, 1),
(1, '后端开发工程师', '全职', 18000.00, 30000.00, '杭州', '本科及以上，熟悉Java/Python，有Spring Boot框架经验', '负责公司后端服务开发工作，参与系统架构设计和优化。', 3, 1),
(1, '产品经理', '全职', 20000.00, 35000.00, '杭州', '本科及以上，3年以上产品经验，有电商经验优先', '负责产品规划和设计，推动产品迭代和用户体验优化。', 2, 1),
-- Tencent positions
(2, '游戏客户端开发', '全职', 20000.00, 40000.00, '深圳', '本科及以上，熟悉C++/Unreal引擎，有游戏开发经验', '负责游戏客户端开发，参与游戏核心系统设计和实现。', 5, 1),
(2, 'iOS开发工程师', '全职', 18000.00, 32000.00, '深圳', '本科及以上，熟悉Swift/Objective-C，有iOS开发经验', '负责iOS客户端开发，优化应用性能和用户体验。', 3, 1),
(2, '算法工程师', '全职', 25000.00, 45000.00, '深圳', '硕士及以上，熟悉机器学习/深度学习算法', '负责推荐系统算法开发和优化，提升用户使用体验。', 2, 1),
-- ByteDance positions
(3, 'Android开发工程师', '全职', 16000.00, 28000.00, '北京', '本科及以上，熟悉Java/Kotlin，有Android开发经验', '负责Android客户端开发，参与应用性能优化和功能迭代。', 4, 1),
(3, '数据分析师', '全职', 15000.00, 25000.00, '北京', '本科及以上，熟悉SQL/Python，有数据分析经验', '负责业务数据分析，为产品决策提供数据支持。', 3, 1),
-- Huawei positions
(4, '嵌入式软件工程师', '全职', 17000.00, 30000.00, '深圳', '本科及以上，熟悉C语言，有嵌入式开发经验', '负责嵌入式软件开发和测试，参与硬件驱动开发。', 6, 1),
(4, '5G通信工程师', '全职', 18000.00, 32000.00, '深圳', '本科及以上，通信工程专业，有5G相关经验优先', '负责5G通信技术研究和产品开发。', 4, 1),
-- Baidu positions
(5, 'AI算法工程师', '全职', 25000.00, 50000.00, '北京', '硕士及以上，熟悉深度学习/NLP，有AI项目经验', '负责人工智能算法研发，参与核心AI产品开发。', 3, 1),
(5, '大数据开发工程师', '全职', 18000.00, 32000.00, '北京', '本科及以上，熟悉Hadoop/Spark，有大数据平台经验', '负责大数据平台建设和维护，支持业务数据需求。', 4, 1);

-- -----------------------------------------------------
-- 9. Seed application records
-- -----------------------------------------------------
INSERT INTO applications (student_id, position_id, company_id, status, resume) VALUES
(1, 1, 1, 1, '张三的简历内容...'),
(1, 5, 2, 2, '张三的简历内容...'),
(1, 7, 3, 3, '张三的简历内容...'),
(2, 2, 1, 1, '李四的简历内容...'),
(2, 4, 2, 2, '李四的简历内容...'),
(2, 8, 3, 1, '李四的简历内容...'),
(3, 3, 1, 3, '王五的简历内容...'),
(3, 6, 2, 1, '王五的简历内容...'),
(4, 1, 1, 2, '赵六的简历内容...'),
(4, 9, 4, 1, '赵六的简历内容...'),
(5, 11, 5, 1, '钱七的简历内容...'),
(6, 12, 5, 2, '孙八的简历内容...');

-- -----------------------------------------------------
-- 10. Seed interview records
-- -----------------------------------------------------
INSERT INTO interviews (application_id, student_id, position_id, company_id, interview_time, location, status, note) VALUES
(3, 1, 7, 3, '2025-01-15 14:00:00', '北京市海淀区中关村大街3号', 1, '请携带简历和身份证件'),
(7, 3, 3, 1, '2025-01-16 10:00:00', '杭州市余杭区文一西路969号', 1, '技术面试，请准备项目介绍'),
(9, 4, 1, 1, '2025-01-17 15:30:00', '杭州市余杭区文一西路969号', 1, '第一轮技术面试');

-- -----------------------------------------------------
-- 11. Seed employment records
-- -----------------------------------------------------
INSERT INTO employment_records (student_id, student_name, company_id, company_name, position_id, position_name, employment_status, sign_date, start_date, salary) VALUES
(3, '王五', 1, '阿里巴巴', 3, '产品经理', 1, '2025-01-10 10:00:00', '2025-02-01 09:00:00', 28000.00),
(4, '赵六', 2, '腾讯科技', 4, '游戏客户端开发', 2, '2025-01-05 14:00:00', '2025-01-15 09:00:00', 35000.00);

-- -----------------------------------------------------
-- 12. Seed employment info records
-- -----------------------------------------------------
INSERT INTO employment_info (title, info_type, content, cover_image, author_name, author_type, author_id, view_count, status) VALUES
('2025届毕业生就业指导手册', '就业指导', '本手册详细介绍了毕业生就业流程、注意事项、政策解读等内容，帮助毕业生顺利就业。', '/images/guide1.jpg', '王教授', 'teacher', 2, 156, 1),
('校园招聘会时间安排', '招聘信息', '2025年春季校园招聘会将于3月15日举行，届时将有50+知名企业参加，欢迎同学们积极参加。', '/images/fair1.jpg', '系统管理员', 'admin', 1, 234, 1),
('企业实习机会汇总', '实习信息', '整理了近期各大企业的实习岗位信息，涵盖互联网、金融、制造等多个行业。', '/images/intern1.jpg', '李副教授', 'teacher', 2, 89, 1);

-- -----------------------------------------------------
-- 13. Seed guidance articles
-- -----------------------------------------------------
INSERT INTO guidance (title, category, content, cover_image, author_name, author_id, view_count, status) VALUES
('简历制作技巧', '简历指导', '从零开始教你制作一份优秀的求职简历，包括格式设计、内容撰写、常见错误等。', '/images/resume.jpg', '王教授', 2, 267, 1),
('面试常见问题及回答', '面试指导', '汇总了面试中最常见的问题，并提供标准答案和答题技巧，助你面试通关。', '/images/interview.jpg', '李副教授', 2, 312, 1),
('职业规划指南', '职业发展', '帮助毕业生明确职业方向，制定长期职业发展计划。', '/images/career.jpg', '张讲师', 3, 189, 1);

-- -----------------------------------------------------
-- 14. Seed announcements
-- -----------------------------------------------------
INSERT INTO announcements (title, category, content, cover_image, author_name, author_id, view_count, status) VALUES
('关于举办2025年春季招聘会的通知', '招聘会通知', '学校定于2025年3月15日在体育馆举办春季招聘会，欢迎各年级学生参加。', '/images/notice1.jpg', '系统管理员', 1, 456, 1),
('毕业生离校手续办理指南', '离校通知', '详细说明毕业生离校前需要办理的各项手续，包括档案转移、户口迁移等。', '/images/notice2.jpg', '系统管理员', 1, 234, 1),
('就业奖学金申请通知', '奖学金', '为鼓励优秀毕业生顺利就业，学校特设就业奖学金，符合条件的同学可以申请。', '/images/notice3.jpg', '系统管理员', 1, 178, 1);

-- -----------------------------------------------------
-- 15. Seed message records
-- -----------------------------------------------------
INSERT INTO messages (user_id, user_type, content, reply, reply_time, status) VALUES
(1, 'student', '请问企业实习需要准备哪些材料？', '实习需要准备个人简历、成绩单、相关证书等材料，具体要求请参考企业发布的招聘信息。', '2025-01-10 15:30:00', 2),
(2, 'student', '如何申请就业奖学金？', '就业奖学金申请表已上传到系统，请下载填写后提交给就业指导中心。', '2025-01-11 09:20:00', 2),
(3, 'student', '请问校园招聘会在哪里举行？', '2025年春季招聘会在学校体育馆举行，时间是3月15日上午9点。', '2025-01-12 14:15:00', 2);

-- -----------------------------------------------------
-- 16. Seed job fair records
-- -----------------------------------------------------
INSERT INTO job_fairs (title, description, location, fair_time, organizer, companies, status) VALUES
('2025年春季校园招聘会', '本次招聘会将有阿里巴巴、腾讯、华为、百度等50+知名企业参加，提供岗位1000+，欢迎同学们积极参加。', '学校体育馆', '2025-03-15 09:00:00', '就业指导中心', '[1,2,3,4,5]', 1),
('互联网专场招聘会', '本次招聘会专注于互联网行业，邀请字节跳动、美团、拼多多等知名企业参加。', '学校就业中心大厅', '2025-04-10 14:00:00', '就业指导中心', '[3,5]', 1);

-- -----------------------------------------------------
-- 17. Seed favorite records
-- -----------------------------------------------------
INSERT INTO favorites (user_id, user_type, target_type, target_id, title, status) VALUES
(1, 'student', 'position', 1, '前端开发工程师', 1),
(1, 'student', 'position', 5, 'iOS开发工程师', 1),
(2, 'student', 'position', 2, '后端开发工程师', 1),
(3, 'student', 'employment_info', 1, '2025届毕业生就业指导手册', 1);

-- -----------------------------------------------------
-- 18. Seed community posts
-- -----------------------------------------------------
INSERT INTO posts (title, content, user_id, user_type, post_type, view_count, like_count, status) VALUES
('求职经验分享：我是如何拿到腾讯offer的', '分享一下我从准备简历到面试通过的整个过程，希望能对正在求职的同学有所帮助。', 3, 'student', '经验分享', 567, 89, 1),
('互联网秋招攻略', '总结了自己参加秋招的经验教训，包括网申、笔试、面试各个环节的准备方法。', 4, 'student', '经验分享', 423, 67, 1);

-- -----------------------------------------------------
-- 19. Seed interview feedback
-- -----------------------------------------------------
INSERT INTO interview_feedback (application_id, student_id, position_id, company_id, feedback_content, rating, feedback_time) VALUES
(1, 1, 1, 1, '面试官很专业，技术问题回答满意，但产品思维还需提升。', 4, '2025-01-20 16:00:00'),
(2, 2, 2, 1, '沟通能力不错，但技术深度有待加强。', 3, '2025-01-21 14:30:00');

-- -----------------------------------------------------
-- 20. Seed system logs
-- -----------------------------------------------------
INSERT INTO system_logs (user_id, user_type, action, description, ip_address, status) VALUES
(1, 'student', '登录', '学生张三登录系统', '192.168.1.100', 1),
(1, 'student', '投递简历', '张三投递了前端开发工程师职位', '192.168.1.100', 1),
(2, 'student', '登录', '学生李四登录系统', '192.168.1.101', 1),
(1, 'admin', '发布公告', '管理员发布了招聘会通知', '192.168.1.50', 1),
(2, 'teacher', '发布指导', '王教授发布了简历制作技巧指导', '192.168.1.60', 1);

-- =====================================================
-- Seed initialization complete
-- =====================================================

-- Query table row counts
SELECT
    (SELECT COUNT(*) FROM students) AS student_count,
    (SELECT COUNT(*) FROM companies) AS company_count,
    (SELECT COUNT(*) FROM positions) AS position_count,
    (SELECT COUNT(*) FROM applications) AS application_count,
    (SELECT COUNT(*) FROM interviews) AS interview_count,
    (SELECT COUNT(*) FROM employment_records) AS employment_record_count,
    (SELECT COUNT(*) FROM employment_info) AS employment_info_count,
    (SELECT COUNT(*) FROM guidance) AS guidance_count,
    (SELECT COUNT(*) FROM announcements) AS announcement_count,
    (SELECT COUNT(*) FROM messages) AS message_count,
    (SELECT COUNT(*) FROM job_fairs) AS job_fair_count,
    (SELECT COUNT(*) FROM favorites) AS favorite_count,
    (SELECT COUNT(*) FROM posts) AS post_count,
    (SELECT COUNT(*) FROM teachers) AS teacher_count,
    (SELECT COUNT(*) FROM admins) AS admin_count,
    (SELECT COUNT(*) FROM colleges) AS college_count,
    (SELECT COUNT(*) FROM majors) AS major_count,
    (SELECT COUNT(*) FROM classes) AS class_count;
