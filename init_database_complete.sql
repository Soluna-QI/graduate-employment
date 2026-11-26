-- =====================================================
-- Graduate Employment Management System - Full Database Initialization Script
-- MySQL 8.0+
-- Includes full table schema and seed records
-- =====================================================

-- Create database
CREATE DATABASE IF NOT EXISTS employment_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE employment_system;

-- =====================================================
-- Truncate existing data
-- =====================================================
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS system_logs;
DROP TABLE IF EXISTS interview_feedback;
DROP TABLE IF EXISTS posts;
DROP TABLE IF EXISTS classes;
DROP TABLE IF EXISTS majors;
DROP TABLE IF EXISTS colleges;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS job_fairs;
DROP TABLE IF EXISTS messages;
DROP TABLE IF EXISTS announcements;
DROP TABLE IF EXISTS guidance;
DROP TABLE IF EXISTS employment_info;
DROP TABLE IF EXISTS employment_records;
DROP TABLE IF EXISTS interviews;
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS positions;
DROP TABLE IF EXISTS companies;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS teachers;
DROP TABLE IF EXISTS admins;

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- Create tables
-- =====================================================

-- 1. Admins table
CREATE TABLE admins (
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

-- 2. Teachers table
CREATE TABLE teachers (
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

-- 3. Colleges table
CREATE TABLE colleges (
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

-- 4. Majors table
CREATE TABLE majors (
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

-- 5. Classes table
CREATE TABLE classes (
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

-- 6. Students table
CREATE TABLE students (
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

-- 7. Companies table
CREATE TABLE companies (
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

-- 8. Positions table
CREATE TABLE positions (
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

-- 9. Applications table
CREATE TABLE applications (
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

-- 10. Interviews table
CREATE TABLE interviews (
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

-- 11. Employment records table
CREATE TABLE employment_records (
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

-- 12. Employment info table
CREATE TABLE employment_info (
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

-- 13. Career guidance table
CREATE TABLE guidance (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='就业指导表';

-- 14. Announcements table
CREATE TABLE announcements (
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

-- 15. Messages table
CREATE TABLE messages (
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

-- 16. Job fairs table
CREATE TABLE job_fairs (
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

-- 17. Favorites table
CREATE TABLE favorites (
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

-- 18. Community posts table
CREATE TABLE posts (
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

-- 19. Interview feedback table
CREATE TABLE interview_feedback (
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

-- 20. System logs table
CREATE TABLE system_logs (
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
-- Insert seed data
-- =====================================================

-- 1. Seed admin records
INSERT INTO admins (username, password, name, email, phone, status) VALUES
('admin', 'admin123', '系统管理员', 'admin@school.edu', '010-12345678', 1);

-- 2. Seed teacher records
INSERT INTO teachers (username, password, name, email, phone, college, title, status) VALUES
('teacher1', 'teacher123', '王教授', 'wang@school.edu', '010-12345679', '信息学院', '教授', 1),
('teacher2', 'teacher123', '李副教授', 'li@school.edu', '010-12345680', '信息学院', '副教授', 1),
('teacher3', 'teacher123', '张讲师', 'zhang@school.edu', '010-12345681', '商学院', '讲师', 1);

-- 3. Seed college records
INSERT INTO colleges (name, code, description, status) VALUES
('信息学院', 'INFO', '计算机科学与技术、软件工程等相关专业', 1),
('商学院', 'BUS', '工商管理、市场营销、财务管理等相关专业', 1),
('工学院', 'ENG', '机械工程、电气工程等相关专业', 1),
('文学院', 'ARTS', '汉语言文学、新闻传播等相关专业', 1);

-- 4. Seed major records
INSERT INTO majors (name, code, college_id, description, status) VALUES
('计算机科学与技术', 'CS', 1, '计算机科学与技术专业', 1),
('软件工程', 'SE', 1, '软件工程专业', 1),
('数据科学', 'DS', 1, '数据科学与大数据技术专业', 1),
('人工智能', 'AI', 1, '人工智能专业', 1),
('工商管理', 'BA', 2, '工商管理专业', 1),
('市场营销', 'MK', 2, '市场营销专业', 1);

-- 5. Seed class records
INSERT INTO classes (name, major_id, college_id, grade, student_count, status) VALUES
('计科1班', 1, 1, '2024级', 35, 1),
('计科2班', 1, 1, '2024级', 32, 1),
('软工1班', 2, 1, '2024级', 30, 1),
('数据科学1班', 3, 1, '2024级', 28, 1),
('人工智能1班', 4, 1, '2024级', 25, 1),
('工管1班', 5, 2, '2024级', 30, 1);

-- 6. Seed student records
INSERT INTO students (student_id, name, password, gender, phone, email, major, grade, `class`, college, college_id, status) VALUES
('2024001', '张三', '123456', '男', '13800138000', 'zhangsan@example.com', '计算机科学与技术', '2024级', '计科1班', '信息学院', 1, 1),
('2024002', '李四', '123456', '女', '13800138001', 'lisi@example.com', '软件工程', '2024级', '软工1班', '信息学院', 1, 1),
('2024003', '王五', '123456', '男', '13800138002', 'wangwu@example.com', '数据科学', '2024级', '数据科学1班', '信息学院', 1, 2),
('2024004', '赵六', '123456', '女', '13800138003', 'zhaoliu@example.com', '人工智能', '2024级', '人工智能1班', '信息学院', 1, 1),
('2024005', '钱七', '123456', '男', '13800138004', 'qianqi@example.com', '工商管理', '2024级', '工管1班', '商学院', 2, 1),
('2024006', '孙八', '123456', '女', '13800138005', 'sunba@example.com', '市场营销', '2024级', '工管1班', '商学院', 2, 1);

-- 7. Seed company records
INSERT INTO companies (company_name, username, password, contact_person, phone, email, address, description, logo, status) VALUES
('阿里巴巴', 'alibaba', '123456', '张经理', '0571-88888888', 'hr@alibaba.com', '杭州市余杭区', '阿里巴巴集团控股有限公司是全球领先的电子商务企业，业务覆盖电商、云计算、数字媒体等。', 'https://logo.clearbit.com/alibaba.com', 1),
('腾讯科技', 'tencent', '123456', '李总监', '0755-88888888', 'hr@tencent.com', '深圳市南山区', '深圳市腾讯计算机系统有限公司是中国领先的互联网企业，业务涵盖社交、游戏、金融等。', 'https://logo.clearbit.com/tencent.com', 1),
('字节跳动', 'bytedance', '123456', '王经理', '010-88888888', 'hr@bytedance.com', '北京市海淀区', '字节跳动是全球领先的互联网科技企业，旗下拥有抖音、今日头条等知名产品。', 'https://logo.clearbit.com/bytedance.com', 1),
('华为技术', 'huawei', '123456', '赵总监', '0755-28788888', 'hr@huawei.com', '深圳市龙岗区', '华为是全球领先的ICT基础设施和智能终端提供商。', 'https://logo.clearbit.com/huawei.com', 1),
('百度', 'baidu', '123456', '孙经理', '010-59928888', 'hr@baidu.com', '北京市海淀区', '百度是全球最大的中文搜索引擎公司，业务涵盖AI、云计算等领域。', 'https://logo.clearbit.com/baidu.com', 1),
('美团', 'meituan', '123456', '周经理', '010-88889999', 'hr@meituan.com', '北京市朝阳区', '美团是中国领先的生活服务电子商务平台，涵盖外卖、酒店、旅游等多个领域。', 'https://logo.clearbit.com/meituan.com', 1),
('小米', 'xiaomi', '123456', '吴经理', '010-88887777', 'hr@xiaomi.com', '北京市海淀区', '小米是一家以智能手机、智能硬件和IoT平台为核心的互联网公司。', 'https://logo.clearbit.com/xiaomi.com', 1),
('网易', 'netease', '123456', '郑经理', '0571-88886666', 'hr@netease.com', '杭州市滨江区', '网易是中国领先的互联网技术公司，提供邮箱、游戏、音乐等多项服务。', 'https://logo.clearbit.com/netease.com', 1);

-- 8. Seed position records
INSERT INTO positions (company_id, position_name, job_type, salary_min, salary_max, location, requirements, description, recruit_num, status) VALUES
-- Alibaba positions
(1, '前端开发工程师', '全职', 15000.00, 25000.00, '杭州', '本科及以上，熟悉Vue/React框架，有3年以上前端开发经验', '负责公司Web前端开发工作，参与产品需求分析和技术方案设计。', 5, 1),
(1, '后端开发工程师', '全职', 18000.00, 30000.00, '杭州', '本科及以上，熟悉Java/Python，有Spring Boot框架经验', '负责公司后端服务开发工作，参与系统架构设计和优化。', 3, 1),
(1, '产品经理', '全职', 20000.00, 35000.00, '杭州', '本科及以上，3年以上产品经验，有电商经验优先', '负责产品规划和设计，推动产品迭代和用户体验优化。', 2, 1),
(1, '前端开发实习生', '实习', 3000.00, 5000.00, '杭州', '本科在读，熟悉HTML/CSS/JavaScript，有Vue/React经验优先', '负责公司Web前端开发工作，参与产品需求分析和技术方案设计。', 10, 1),
-- Tencent positions
(2, '游戏客户端开发', '全职', 20000.00, 40000.00, '深圳', '本科及以上，熟悉C++/Unreal引擎，有游戏开发经验', '负责游戏客户端开发，参与游戏核心系统设计和实现。', 5, 1),
(2, 'iOS开发工程师', '全职', 18000.00, 32000.00, '深圳', '本科及以上，熟悉Swift/Objective-C，有iOS开发经验', '负责iOS客户端开发，优化应用性能和用户体验。', 3, 1),
(2, '算法工程师', '全职', 25000.00, 45000.00, '深圳', '硕士及以上，熟悉机器学习/深度学习算法', '负责推荐系统算法开发和优化，提升用户使用体验。', 2, 1),
(2, '运营实习生', '实习', 2500.00, 4000.00, '深圳', '本科在读，对互联网运营感兴趣，有较强的文字功底', '负责产品运营工作，包括内容编辑、活动策划、用户运营等。', 8, 1),
-- ByteDance positions
(3, 'Android开发工程师', '全职', 16000.00, 28000.00, '北京', '本科及以上，熟悉Java/Kotlin，有Android开发经验', '负责Android客户端开发，参与应用性能优化和功能迭代。', 4, 1),
(3, '数据分析师', '全职', 15000.00, 25000.00, '北京', '本科及以上，熟悉SQL/Python，有数据分析经验', '负责业务数据分析，为产品决策提供数据支持。', 3, 1),
(3, 'UI设计实习生', '实习', 3500.00, 5500.00, '北京', '本科在读，美术设计相关专业，熟练使用PS/AI/Figma', '负责产品UI设计工作，参与设计规范制定。', 5, 1),
-- Huawei positions
(4, '嵌入式软件工程师', '全职', 17000.00, 30000.00, '深圳', '本科及以上，熟悉C语言，有嵌入式开发经验', '负责嵌入式软件开发和测试，参与硬件驱动开发。', 6, 1),
(4, '技术文档撰写(兼职)', '兼职', 150.00, 200.00, '深圳', '本科及以上，有技术文档撰写经验，熟悉技术写作规范', '负责技术文档的撰写和整理工作，按篇计费。', 3, 1),
-- Baidu positions
(5, '深度学习工程师', '全职', 25000.00, 45000.00, '北京', '硕士及以上，熟悉深度学习框架，有NLP/CV经验', '负责深度学习模型开发和优化，参与AI产品研发。', 3, 1),
(5, '线上客服(兼职)', '兼职', 120.00, 150.00, '北京', '大专及以上，普通话标准，有客服经验优先', '负责线上客户咨询解答工作，可远程办公。', 10, 1),
-- Meituan positions
(6, 'Java开发工程师', '全职', 18000.00, 30000.00, '北京', '本科及以上，熟悉Java/Spring，有分布式系统经验优先', '负责后端服务开发，参与系统架构设计。', 8, 1),
(6, '产品运营', '全职', 12000.00, 20000.00, '北京', '本科及以上，有运营经验，数据分析能力强', '负责产品运营策略制定和执行。', 5, 1),
-- Xiaomi positions
(7, 'Android开发工程师', '全职', 18000.00, 32000.00, '北京', '本科及以上，熟悉Kotlin/Java，有MIUI开发经验优先', '负责MIUI系统应用开发。', 6, 1),
(7, 'IoT嵌入式工程师', '全职', 17000.00, 28000.00, '北京', '本科及以上，熟悉C语言，有嵌入式开发经验', '负责IoT设备固件开发。', 4, 1),
-- NetEase positions
(8, '游戏开发工程师', '全职', 20000.00, 35000.00, '杭州', '本科及以上，熟悉Unity/C#，有游戏项目经验', '负责游戏客户端开发。', 10, 1),
(8, '游戏策划', '全职', 15000.00, 25000.00, '杭州', '本科及以上，热爱游戏，有游戏策划经验', '负责游戏系统设计和数值策划。', 6, 1);

-- 9. Seed guidance articles
INSERT INTO guidance (title, category, content, cover_image, author_name, author_id, view_count, status) VALUES
('如何写出一份优秀的简历', '简历指导', 
'从零开始教你制作一份优秀的求职简历，包括格式设计、内容撰写、常见错误等。本文将详细介绍简历的基本结构、关键要素、排版技巧，以及如何根据不同岗位调整简历内容。', 
'https://images.unsplash.com/photo-1586281380349-632531db7ed4?w=800', 
'王教授', 1, 1234, 1),

('面试常见问题解答', '面试指导', 
'汇总了面试中最常见的问题，并提供标准答案和答题技巧。包括自我介绍、职业规划、优缺点分析、薪资谈判等内容，助你面试通关。', 
'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=800', 
'李副教授', 2, 2567, 1),

('职业规划指南', '职业规划', 
'帮助毕业生明确职业方向，制定长期职业发展计划。包括自我认知、行业分析、职业选择策略等内容，为你的职业生涯奠定基础。', 
'https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800', 
'张讲师', 3, 1890, 1),

('职场新人必备技能', '职业发展', 
'初入职场的新人需要掌握哪些技能？本文将从沟通能力、时间管理、团队协作、问题解决四个维度进行详细讲解。', 
'https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=800', 
'王教授', 1, 189, 1),

('互联网公司面试攻略', '面试指导',
'详细介绍互联网大厂的面试流程，包括简历筛选、笔试、技术面试、HR面试等环节。分享阿里、腾讯、字节等公司的面试真题和解题思路。',
'https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=800',
'李副教授', 2, 356, 1),

('Python面试题精讲', '面试指导',
'汇总Python面试中的高频问题，包括基础语法、数据结构、面向对象、并发编程、Web开发等内容。每个问题都配有详细解答和代码示例。',
'https://images.unsplash.com/photo-1526379095098-d400fd0bf935?w=800',
'王教授', 1, 512, 1);

-- 10. Seed announcements
INSERT INTO announcements (title, category, content, cover_image, author_name, author_id, view_count, status) VALUES
('2025年春季校园招聘会通知', '招聘信息', 
'学校定于2025年4月15日在体育馆举办春季招聘会，届时将有阿里巴巴、腾讯、华为、百度等50+知名企业参加，提供岗位1000+。欢迎各年级学生积极参加，建议携带多份简历，着装得体。', 
'https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800', 
'系统管理员', 1, 3456, 1),

('毕业生离校手续办理指南', '办事指南', 
'详细说明毕业生离校前需要办理的各项手续，包括档案转移、户口迁移、党团关系转接、图书归还、宿舍退宿等。请同学们按时办理，以免影响正常离校。', 
'https://images.unsplash.com/photo-1450101499163-c8848c66ca85?w=800', 
'系统管理员', 1, 2345, 1),

('就业奖学金申请通知', '奖学金', 
'为鼓励优秀毕业生顺利就业，学校特设就业奖学金。一等奖5000元，二等奖3000元，三等奖1000元。符合条件的同学请在规定时间内提交申请材料。', 
'https://images.unsplash.com/photo-1554224155-8d04cb21cd6c?w=800', 
'系统管理员', 1, 1890, 1),

('2025届毕业生就业意向调查通知', '调查通知',
'为更好地了解毕业生就业意向，做好就业指导服务工作，现面向2025届毕业生开展就业意向调查。请同学们认真填写调查问卷，截止时间为2025年3月31日。',
'https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800',
'系统管理员', 1, 234, 1),

('关于2025年暑期实习推荐的通知', '实习通知',
'学校与多家知名企业合作，为同学们提供暑期实习机会。包括阿里巴巴、腾讯、字节跳动、华为等公司的实习岗位。有意向的同学请在系统内提交申请。',
'https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=800',
'系统管理员', 1, 456, 1),

('公务员考试备考指导讲座通知', '讲座通知',
'学校就业指导中心将举办公务员考试备考指导讲座，邀请资深讲师讲解考试重点、备考策略。讲座时间：2025年3月20日14:00，地点：学术报告厅。',
'https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=800',
'系统管理员', 1, 189, 1),

('高校毕业生就业创业政策解读', '政策解读',
'详细解读国家和地方高校毕业生就业创业优惠政策，包括税收减免、创业补贴、社保补贴、住房补贴等内容。帮助毕业生充分了解并享受相关政策红利。',
'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=800',
'系统管理员', 1, 567, 1);

-- 11. Seed employment info records
INSERT INTO employment_info (title, info_type, content, cover_image, author_name, author_type, author_id, view_count, status) VALUES
('2025年互联网行业就业趋势分析', '就业指导', 
'本文分析了2025年互联网行业的就业趋势，包括热门岗位、薪资水平、技能需求等方面的变化。AI相关岗位需求持续增长，传统互联网岗位趋于稳定。',
'https://images.unsplash.com/photo-1504868584819-f8e8b4b6d7e3?w=800',
'王教授', 'teacher', 1, 234, 1),

('应届生如何谈薪资', '求职技巧',
'很多应届生在面试时不清楚如何谈薪资。本文详细讲解薪资谈判技巧，包括如何了解市场行情、如何设定心理预期、如何与HR沟通等。',
'https://images.unsplash.com/photo-1579621970563-ebec7560ff3e?w=800',
'李副教授', 'teacher', 2, 456, 1),

('试用期注意事项', '职场须知',
'试用期是新员工适应公司的重要阶段。本文详细介绍试用期权益保障、常见问题处理、转正注意事项等内容。',
'https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800',
'张讲师', 'teacher', 3, 189, 1);

-- 12. Seed job fair records
INSERT INTO job_fairs (title, description, location, fair_time, organizer, status) VALUES
('2025年春季校园招聘会', '2025年春季大型校园招聘会，预计50+企业参加，提供1000+岗位', '学校体育馆', '2025-04-15 09:00:00', '就业指导中心', 1),
('互联网专场招聘会', '互联网企业专场招聘会，包括阿里巴巴、腾讯、字节等知名企业', '大学生活动中心', '2025-04-20 14:00:00', '信息学院', 1);

-- =====================================================
-- Row count summary
-- =====================================================
SELECT '========== 数据初始化完成 ==========' AS message;
SELECT '管理员' as 类型, COUNT(*) as 数量 FROM admins
UNION ALL SELECT '教师', COUNT(*) FROM teachers
UNION ALL SELECT '学院', COUNT(*) FROM colleges
UNION ALL SELECT '专业', COUNT(*) FROM majors
UNION ALL SELECT '班级', COUNT(*) FROM classes
UNION ALL SELECT '学生', COUNT(*) FROM students
UNION ALL SELECT '企业', COUNT(*) FROM companies
UNION ALL SELECT '职位', COUNT(*) FROM positions
UNION ALL SELECT '就业指导', COUNT(*) FROM guidance
UNION ALL SELECT '公告', COUNT(*) FROM announcements
UNION ALL SELECT '就业信息', COUNT(*) FROM employment_info
UNION ALL SELECT '招聘会', COUNT(*) FROM job_fairs;
