-- =====================================================
-- Graduate Employment Management System - MySQL Initialization Script
-- Version: 1.0.0
-- Created: 2025-03-21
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
-- 1. Colleges table
-- -----------------------------------------------------
DROP TABLE IF EXISTS colleges;
CREATE TABLE colleges (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '学院名称',
    code VARCHAR(20) COMMENT '学院代码',
    description TEXT COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学院表';

-- -----------------------------------------------------
-- 2. Majors table
-- -----------------------------------------------------
DROP TABLE IF EXISTS majors;
CREATE TABLE majors (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '专业名称',
    code VARCHAR(20) COMMENT '专业代码',
    college_id INT COMMENT '学院ID',
    description TEXT COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_code (code),
    INDEX idx_college_id (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专业表';

-- -----------------------------------------------------
-- 3. Classes table
-- -----------------------------------------------------
DROP TABLE IF EXISTS clazzes;
CREATE TABLE clazzes (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '班级名称',
    major_id INT COMMENT '专业ID',
    college_id INT COMMENT '学院ID',
    grade VARCHAR(20) COMMENT '年级',
    student_count INT DEFAULT 0 COMMENT '学生人数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_grade (grade),
    INDEX idx_major_id (major_id),
    INDEX idx_college_id (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级表';

-- -----------------------------------------------------
-- 4. Admins table
-- -----------------------------------------------------
DROP TABLE IF EXISTS admins;
CREATE TABLE admins (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(100) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(100) COMMENT '姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- -----------------------------------------------------
-- 5. Teachers table
-- -----------------------------------------------------
DROP TABLE IF EXISTS teachers;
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
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_college (college)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师表';

-- -----------------------------------------------------
-- 6. Students table
-- -----------------------------------------------------
DROP TABLE IF EXISTS students;
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id VARCHAR(50) UNIQUE NOT NULL COMMENT '学号',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    major VARCHAR(100) COMMENT '专业',
    major_id INT COMMENT '专业ID',
    grade VARCHAR(20) COMMENT '年级',
    `class` VARCHAR(50) COMMENT '班级',
    class_id INT COMMENT '班级ID',
    college VARCHAR(100) COMMENT '学院',
    college_id INT COMMENT '学院ID',
    resume TEXT COMMENT '简历',
    avatar VARCHAR(255) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态 1:未就业 2:已就业 3:考研 4:其他',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_email (email),
    INDEX idx_major (major),
    INDEX idx_status (status),
    INDEX idx_college (college_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- -----------------------------------------------------
-- 7. Companies table
-- -----------------------------------------------------
DROP TABLE IF EXISTS companies;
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
    audit_status TINYINT DEFAULT 0 COMMENT '审核状态 0:待审核 1:已通过 2:已拒绝',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 2:禁用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status),
    INDEX idx_company_name (company_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业表';

-- -----------------------------------------------------
-- 8. Positions table
-- -----------------------------------------------------
DROP TABLE IF EXISTS positions;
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
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_company_id (company_id),
    INDEX idx_position_name (position_name),
    INDEX idx_location (location),
    INDEX idx_status (status),
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='职位表';

-- -----------------------------------------------------
-- 9. Applications table
-- -----------------------------------------------------
DROP TABLE IF EXISTS applications;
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

-- -----------------------------------------------------
-- 10. Interviews table
-- -----------------------------------------------------
DROP TABLE IF EXISTS interviews;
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
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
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
-- 11. Interview feedback table
-- -----------------------------------------------------
DROP TABLE IF EXISTS interview_feedbacks;
CREATE TABLE interview_feedbacks (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    application_id INT NOT NULL COMMENT '投递记录ID',
    student_id INT NOT NULL COMMENT '学生ID',
    position_id INT NOT NULL COMMENT '职位ID',
    company_id INT NOT NULL COMMENT '企业ID',
    feedback_content TEXT COMMENT '反馈内容',
    rating INT COMMENT '评分 1-5分',
    feedback_time TIMESTAMP NULL COMMENT '反馈时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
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
-- 12. Employment records table
-- -----------------------------------------------------
DROP TABLE IF EXISTS employment_records;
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
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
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
-- 13. Student guidance table
-- -----------------------------------------------------
DROP TABLE IF EXISTS student_guidances;
CREATE TABLE student_guidances (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id INT NOT NULL COMMENT '学生ID',
    teacher_id INT NOT NULL COMMENT '教师ID',
    guidance_type VARCHAR(50) COMMENT '指导类型',
    content TEXT COMMENT '指导内容',
    follow_up_status TINYINT DEFAULT 0 COMMENT '跟进状态 0:待跟进 1:已跟进',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_teacher_id (teacher_id),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生指导表';

-- -----------------------------------------------------
-- 14. Guidance articles table
-- -----------------------------------------------------
DROP TABLE IF EXISTS guidances;
CREATE TABLE guidances (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category VARCHAR(50) COMMENT '分类',
    content TEXT COMMENT '内容',
    cover_image VARCHAR(255) COMMENT '封面图',
    author_name VARCHAR(20) COMMENT '作者姓名',
    author_id INT NOT NULL COMMENT '作者ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_author_id (author_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指导信息表';

-- -----------------------------------------------------
-- 15. Announcements table
-- -----------------------------------------------------
DROP TABLE IF EXISTS announcements;
CREATE TABLE announcements (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category VARCHAR(50) COMMENT '分类',
    content TEXT COMMENT '内容',
    cover_image VARCHAR(255) COMMENT '封面图',
    author_name VARCHAR(20) COMMENT '作者姓名',
    author_type VARCHAR(20) COMMENT '作者类型 admin/teacher',
    author_id INT NOT NULL COMMENT '作者ID',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶 0:否 1:是',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_author_id (author_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- -----------------------------------------------------
-- 16. Employment info table
-- -----------------------------------------------------
DROP TABLE IF EXISTS employment_infos;
CREATE TABLE employment_infos (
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
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_info_type (info_type),
    INDEX idx_author_type (author_type),
    INDEX idx_author_id (author_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='就业信息表';

-- -----------------------------------------------------
-- 17. Job fairs table
-- -----------------------------------------------------
DROP TABLE IF EXISTS job_fairs;
CREATE TABLE job_fairs (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    description TEXT COMMENT '描述',
    location VARCHAR(255) COMMENT '地点',
    fair_time TIMESTAMP NULL COMMENT '举办时间',
    organizer VARCHAR(100) COMMENT '主办方',
    companies TEXT COMMENT '参与企业（JSON格式）',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:删除',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_fair_time (fair_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='招聘会表';

-- -----------------------------------------------------
-- 18. Community posts table
-- -----------------------------------------------------
DROP TABLE IF EXISTS posts;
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
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_user_type (user_type),
    INDEX idx_post_type (post_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子表';

-- -----------------------------------------------------
-- 19. Messages table
-- -----------------------------------------------------
DROP TABLE IF EXISTS messages;
CREATE TABLE messages (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id INT NOT NULL COMMENT '用户ID',
    user_type VARCHAR(20) COMMENT '用户类型',
    content TEXT COMMENT '内容',
    reply TEXT COMMENT '回复',
    reply_time TIMESTAMP NULL COMMENT '回复时间',
    status TINYINT DEFAULT 0 COMMENT '状态 0:未回复 1:已回复',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_user_type (user_type),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='留言表';

-- -----------------------------------------------------
-- 20. System logs table
-- -----------------------------------------------------
DROP TABLE IF EXISTS system_logs;
CREATE TABLE system_logs (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id INT COMMENT '用户ID',
    user_type VARCHAR(20) COMMENT '用户类型',
    action VARCHAR(100) COMMENT '操作类型',
    description TEXT COMMENT '操作描述',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent TEXT COMMENT '用户代理',
    status TINYINT DEFAULT 1 COMMENT '状态 1:成功 0:失败',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_user_type (user_type),
    INDEX idx_action (action),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统日志表';

-- =====================================================
-- Insert initial seed data
-- =====================================================

-- -----------------------------------------------------
-- 1. Seed college records
-- -----------------------------------------------------
INSERT INTO colleges (name, code, description, status) VALUES
('信息科学与工程学院', 'INFO', '计算机科学与技术、软件工程、人工智能等相关专业', 1),
('商学院', 'BUS', '工商管理、市场营销、财务管理等相关专业', 1),
('机械工程学院', 'ENG', '机械工程、电气工程等相关专业', 1),
('人文学院', 'ARTS', '汉语言文学、新闻传播等相关专业', 1),
('外国语学院', 'FL', '英语、日语等相关专业', 1);

-- -----------------------------------------------------
-- 2. Seed major records
-- -----------------------------------------------------
INSERT INTO majors (name, code, college_id, description, status) VALUES
('计算机科学与技术', 'CS', 1, '计算机科学与技术专业', 1),
('软件工程', 'SE', 1, '软件工程专业', 1),
('数据科学与大数据技术', 'DS', 1, '数据科学与大数据技术专业', 1),
('人工智能', 'AI', 1, '人工智能专业', 1),
('网络工程', 'NE', 1, '网络工程专业', 1),
('工商管理', 'BA', 2, '工商管理专业', 1),
('市场营销', 'MK', 2, '市场营销专业', 1),
('财务管理', 'FM', 2, '财务管理专业', 1),
('机械工程', 'ME', 3, '机械工程专业', 1),
('电气工程及其自动化', 'EE', 3, '电气工程及其自动化专业', 1),
('汉语言文学', 'CL', 4, '汉语言文学专业', 1),
('英语', 'EN', 5, '英语专业', 1);

-- -----------------------------------------------------
-- 3. Seed class records
-- -----------------------------------------------------
INSERT INTO clazzes (name, major_id, college_id, grade, student_count, status) VALUES
('计科2401班', 1, 1, '2024级', 35, 1),
('计科2402班', 1, 1, '2024级', 32, 1),
('软工2401班', 2, 1, '2024级', 30, 1),
('数据科学2401班', 3, 1, '2024级', 28, 1),
('人工智能2401班', 4, 1, '2024级', 25, 1),
('工管2401班', 6, 2, '2024级', 30, 1),
('机械2401班', 9, 3, '2024级', 28, 1);

-- -----------------------------------------------------
-- 4. Seed admin records (BCrypt encrypted password)
-- -----------------------------------------------------
INSERT INTO admins (username, password, name, email, phone, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'admin@school.edu.cn', '010-12345678', 1);

-- -----------------------------------------------------
-- 5. Seed teacher records
-- -----------------------------------------------------
INSERT INTO teachers (username, password, name, email, phone, college, title, status) VALUES
('teacher001', 'teacher123', '王明教授', 'wangming@school.edu.cn', '010-12345679', '信息科学与工程学院', '教授', 1),
('teacher002', 'teacher123', '李华副教授', 'lihua@school.edu.cn', '010-12345680', '信息科学与工程学院', '副教授', 1),
('teacher003', 'teacher123', '张伟讲师', 'zhangwei@school.edu.cn', '010-12345681', '商学院', '讲师', 1),
('teacher004', 'teacher123', '刘芳教授', 'liufang@school.edu.cn', '010-12345682', '机械工程学院', '教授', 1),
('teacher005', 'teacher123', '陈静副教授', 'chenjing@school.edu.cn', '010-12345683', '人文学院', '副教授', 1);

-- -----------------------------------------------------
-- 6. Seed student records
-- -----------------------------------------------------
INSERT INTO students (student_id, name, password, gender, phone, email, major, major_id, grade, `class`, class_id, college, college_id, status) VALUES
('2024001001', '张三', '123456', '男', '13800138001', 'zhangsan@stu.school.edu.cn', '计算机科学与技术', 1, '2024级', '计科2401班', 1, '信息科学与工程学院', 1, 1),
('2024001002', '李四', '123456', '女', '13800138002', 'lisi@stu.school.edu.cn', '计算机科学与技术', 1, '2024级', '计科2401班', 1, '信息科学与工程学院', 1, 1),
('2024001003', '王五', '123456', '男', '13800138003', 'wangwu@stu.school.edu.cn', '软件工程', 2, '2024级', '软工2401班', 3, '信息科学与工程学院', 1, 2),
('2024001004', '赵六', '123456', '女', '13800138004', 'zhaoliu@stu.school.edu.cn', '数据科学与大数据技术', 3, '2024级', '数据科学2401班', 4, '信息科学与工程学院', 1, 1),
('2024001005', '钱七', '123456', '男', '13800138005', 'qianqi@stu.school.edu.cn', '人工智能', 4, '2024级', '人工智能2401班', 5, '信息科学与工程学院', 1, 3),
('2024001006', '孙八', '123456', '女', '13800138006', 'sunba@stu.school.edu.cn', '工商管理', 6, '2024级', '工管2401班', 6, '商学院', 2, 1),
('2024001007', '周九', '123456', '男', '13800138007', 'zhoujiu@stu.school.edu.cn', '市场营销', 7, '2024级', '工管2401班', 6, '商学院', 2, 2),
('2024001008', '吴十', '123456', '女', '13800138008', 'wushi@stu.school.edu.cn', '机械工程', 9, '2024级', '机械2401班', 7, '机械工程学院', 3, 1),
('2024001009', '郑十一', '123456', '男', '13800138009', 'zhengshiyi@stu.school.edu.cn', '电气工程及其自动化', 10, '2024级', '机械2401班', 7, '机械工程学院', 3, 1),
('2024001010', '王小明', '123456', '男', '13800138010', 'wangxiaoming@stu.school.edu.cn', '汉语言文学', 11, '2024级', '计科2402班', 2, '人文学院', 4, 1),
('2024001011', '李小花', '123456', '女', '13800138011', 'lixiaohua@stu.school.edu.cn', '英语', 12, '2024级', '计科2402班', 2, '外国语学院', 5, 1),
('2024001012', '张小龙', '123456', '男', '13800138012', 'zhangxiaolong@stu.school.edu.cn', '网络工程', 5, '2024级', '计科2402班', 2, '信息科学与工程学院', 1, 4);

-- -----------------------------------------------------
-- 7. Seed company records
-- -----------------------------------------------------
INSERT INTO companies (company_name, username, password, contact_person, phone, email, address, description, audit_status, status) VALUES
('阿里巴巴集团', 'alibaba', '123456', '张经理', '0571-88888888', 'hr@alibaba.com', '浙江省杭州市余杭区文一西路969号', '阿里巴巴集团控股有限公司是全球领先的电子商务企业，业务覆盖电商、云计算、数字媒体、物流等领域。', 1, 1),
('腾讯科技', 'tencent', '123456', '李总监', '0755-88888888', 'hr@tencent.com', '广东省深圳市南山区科技园腾讯大厦', '深圳市腾讯计算机系统有限公司是中国领先的互联网企业，业务涵盖社交、游戏、金融、云服务等。', 1, 1),
('字节跳动', 'bytedance', '123456', '王经理', '010-88888888', 'hr@bytedance.com', '北京市海淀区北三环西路43号', '字节跳动是全球领先的互联网科技企业，旗下拥有抖音、今日头条、西瓜视频等知名产品。', 1, 1),
('华为技术有限公司', 'huawei', '123456', '赵总监', '0755-28788888', 'hr@huawei.com', '广东省深圳市龙岗区坂田华为基地', '华为是全球领先的ICT基础设施和智能终端提供商，业务遍及170多个国家。', 1, 1),
('百度在线网络技术', 'baidu', '123456', '孙经理', '010-59928888', 'hr@baidu.com', '北京市海淀区上地十街10号百度大厦', '百度是全球最大的中文搜索引擎公司，业务涵盖AI、云计算、自动驾驶等领域。', 1, 1),
('美团点评', 'meituan', '123456', '周经理', '010-56118888', 'hr@meituan.com', '北京市朝阳区望京东路6号', '美团是中国领先的生活服务电子商务平台，提供餐饮、外卖、酒店、旅游等服务。', 1, 1),
('京东集团', 'jd', '123456', '吴经理', '010-89198888', 'hr@jd.com', '北京市亦庄经济技术开发区科创十一街18号院', '京东是中国领先的自营式电商企业，业务涵盖电商、物流、金融等领域。', 1, 1),
('小米科技', 'xiaomi', '123456', '郑经理', '010-60608888', 'hr@xiaomi.com', '北京市海淀区清河中街68号华润五彩城', '小米是一家以手机、智能硬件和IoT平台为核心的互联网公司。', 1, 1),
('网易公司', 'netease', '123456', '刘经理', '0571-89888888', 'hr@netease.com', '浙江省杭州市滨江区网商路599号', '网易是中国领先的互联网公司，业务涵盖游戏、音乐、电商、教育等领域。', 1, 1),
('滴滴出行', 'didi', '123456', '陈经理', '010-83048888', 'hr@didi.com', '北京市海淀区东北旺西路8号中关村软件园', '滴滴是全球领先的移动出行平台，提供出租车、快车、专车、顺风车等服务。', 1, 1);

-- -----------------------------------------------------
-- 8. Seed position records
-- -----------------------------------------------------
INSERT INTO positions (company_id, position_name, job_type, salary_min, salary_max, location, requirements, description, recruit_num, status) VALUES
-- Alibaba positions
(1, '前端开发工程师', '全职', 18000.00, 30000.00, '杭州', '本科及以上学历，熟悉Vue/React框架，有2年以上前端开发经验，熟悉小程序开发优先', '负责公司核心业务的前端开发工作，参与产品需求分析和技术方案设计，持续优化用户体验。', 5, 1),
(1, 'Java后端开发工程师', '全职', 20000.00, 35000.00, '杭州', '本科及以上学历，熟悉Java、Spring Boot框架，有分布式系统开发经验', '负责公司后端服务开发工作，参与系统架构设计和性能优化，保障系统稳定运行。', 3, 1),
(1, '产品经理', '全职', 22000.00, 40000.00, '杭州', '本科及以上学历，3年以上产品经验，有电商或金融产品经验优先', '负责产品规划和设计，推动产品迭代和用户体验优化，协调各方资源完成产品目标。', 2, 1),
(1, '算法工程师', '全职', 30000.00, 50000.00, '杭州', '硕士及以上学历，熟悉机器学习、深度学习算法，有推荐系统经验优先', '负责推荐算法研发和优化，提升用户使用体验和业务指标。', 3, 1),
-- Tencent positions
(2, '游戏客户端开发工程师', '全职', 22000.00, 45000.00, '深圳', '本科及以上学历，熟悉C++、Unreal/Unity引擎，有游戏开发经验', '负责游戏客户端开发和性能优化，参与游戏核心系统设计和实现。', 5, 1),
(2, 'iOS开发工程师', '全职', 20000.00, 35000.00, '深圳', '本科及以上学历，熟悉Swift/Objective-C，有iOS开发经验，熟悉音视频优先', '负责iOS客户端开发，优化应用性能和用户体验。', 3, 1),
(2, '深度学习算法工程师', '全职', 28000.00, 50000.00, '深圳', '硕士及以上学历，熟悉深度学习、计算机视觉或NLP', '负责AI算法研发，参与核心AI产品开发。', 2, 1),
-- ByteDance positions
(3, 'Android开发工程师', '全职', 18000.00, 32000.00, '北京', '本科及以上学历，熟悉Java/Kotlin，有Android开发经验', '负责Android客户端开发，参与应用性能优化和功能迭代。', 4, 1),
(3, '数据分析师', '全职', 16000.00, 28000.00, '北京', '本科及以上学历，熟悉SQL、Python，有数据分析经验', '负责业务数据分析，为产品决策提供数据支持。', 3, 1),
(3, '内容运营', '全职', 12000.00, 20000.00, '北京', '本科及以上学历，熟悉内容平台运营，有短视频运营经验优先', '负责内容策划和运营，提升用户活跃度和内容质量。', 5, 1),
-- Huawei positions
(4, '嵌入式软件工程师', '全职', 18000.00, 35000.00, '深圳', '本科及以上学历，熟悉C语言，有嵌入式开发经验，了解通信协议', '负责嵌入式软件开发和测试，参与硬件驱动开发。', 6, 1),
(4, '5G通信工程师', '全职', 20000.00, 38000.00, '深圳', '本科及以上学历，通信工程专业，有5G相关经验优先', '负责5G通信技术研究和产品开发。', 4, 1),
(4, '硬件工程师', '全职', 18000.00, 32000.00, '深圳', '本科及以上学历，电子相关专业，熟悉电路设计', '负责硬件产品设计和测试，参与新产品开发。', 3, 1),
-- Baidu positions
(5, 'AI算法工程师', '全职', 28000.00, 55000.00, '北京', '硕士及以上学历，熟悉深度学习、NLP，有AI项目经验', '负责人工智能算法研发，参与核心AI产品开发。', 3, 1),
(5, '大数据开发工程师', '全职', 20000.00, 35000.00, '北京', '本科及以上学历，熟悉Hadoop/Spark，有大数据平台经验', '负责大数据平台建设和维护，支持业务数据需求。', 4, 1),
-- Meituan positions
(6, '后端开发工程师', '全职', 18000.00, 30000.00, '北京', '本科及以上学历，熟悉Java/Go，有微服务开发经验', '负责核心业务后端开发，参与系统架构设计。', 4, 1),
(6, '前端开发工程师', '全职', 16000.00, 28000.00, '北京', '本科及以上学历，熟悉Vue/React，有移动端开发经验', '负责前端开发和性能优化，提升用户体验。', 3, 1),
-- JD.com positions
(7, '物流算法工程师', '全职', 22000.00, 40000.00, '北京', '硕士及以上学历，熟悉运筹优化、机器学习', '负责物流路径优化、仓储调度算法研发。', 2, 1),
(7, '供应链管理管培生', '全职', 12000.00, 18000.00, '北京', '本科及以上学历，物流、管理相关专业，有实习经验优先', '参与供应链全流程管理，学习业务知识。', 5, 1),
-- Xiaomi positions
(8, 'IoT开发工程师', '全职', 20000.00, 35000.00, '北京', '本科及以上学历，熟悉嵌入式开发、物联网协议', '负责IoT设备开发和协议对接。', 4, 1),
(8, 'UI设计师', '全职', 14000.00, 25000.00, '北京', '本科及以上学历，熟悉Figma/Sketch，有移动端设计经验', '负责产品UI设计，参与用户体验优化。', 2, 1),
-- NetEase positions
(9, '游戏服务端开发工程师', '全职', 20000.00, 40000.00, '杭州', '本科及以上学历，熟悉C++/Go，有游戏服务端经验', '负责游戏服务端开发，保障服务器稳定运行。', 4, 1),
(9, '音乐产品运营', '全职', 10000.00, 18000.00, '杭州', '本科及以上学历，热爱音乐，有内容运营经验', '负责音乐内容运营和用户活动策划。', 3, 1),
-- Didi positions
(10, '算法工程师（自动驾驶）', '全职', 35000.00, 60000.00, '北京', '博士学历优先，熟悉深度学习、计算机视觉、SLAM', '负责自动驾驶算法研发。', 2, 1),
(10, 'Java开发工程师', '全职', 18000.00, 32000.00, '北京', '本科及以上学历，熟悉Java、Spring Cloud', '负责核心业务系统开发。', 4, 1);

-- -----------------------------------------------------
-- 9. Seed application records
-- -----------------------------------------------------
INSERT INTO applications (student_id, position_id, company_id, status, resume) VALUES
(1, 1, 1, 1, '张三的个人简历\n\n基本信息：\n姓名：张三\n性别：男\n学历：本科\n专业：计算机科学与技术\n\n技能：\n- 熟悉Vue、React前端框架\n- 熟悉JavaScript、TypeScript\n- 有小程序开发经验\n\n项目经验：\n1. 校园二手交易平台 - 前端负责人\n2. 在线教育系统 - 全栈开发'),
(1, 6, 2, 2, '张三的简历...'),
(1, 8, 3, 3, '张三的简历...'),
(2, 2, 1, 1, '李四的个人简历\n\n基本信息：\n姓名：李四\n性别：女\n学历：本科\n专业：计算机科学与技术\n\n技能：\n- 熟悉Java、Spring Boot\n- 熟悉MySQL、Redis\n- 有分布式系统开发经验'),
(2, 7, 2, 2, '李四的简历...'),
(2, 16, 5, 1, '李四的简历...'),
(3, 3, 1, 3, '王五的个人简历\n\n基本信息：\n姓名：王五\n性别：男\n学历：本科\n专业：软件工程\n\n技能：\n- 熟悉产品设计流程\n- 熟练使用Axure、Figma\n- 有产品实习经验'),
(3, 11, 3, 1, '王五的简历...'),
(4, 4, 1, 2, '赵六的个人简历...'),
(4, 12, 4, 1, '赵六的简历...'),
(5, 15, 5, 1, '钱七的个人简历...'),
(6, 17, 6, 2, '孙八的个人简历...'),
(7, 18, 6, 1, '周九的个人简历...'),
(8, 13, 4, 1, '吴十的个人简历...'),
(9, 14, 4, 2, '郑十一的个人简历...'),
(10, 20, 7, 1, '王小明的简历...'),
(11, 21, 8, 1, '李小花的简历...'),
(12, 25, 10, 1, '张小龙的简历...');

-- -----------------------------------------------------
-- 10. Seed interview records
-- -----------------------------------------------------
INSERT INTO interviews (application_id, student_id, position_id, company_id, interview_time, location, status, note) VALUES
(3, 1, 8, 3, '2025-04-15 14:00:00', '字节跳动北京总部-海淀区北三环西路43号', 1, '请携带简历和身份证件，准时参加面试'),
(8, 3, 3, 1, '2025-04-16 10:00:00', '阿里巴巴杭州总部-余杭区文一西路969号', 1, '产品经理岗位面试，请准备产品分析报告'),
(9, 4, 4, 1, '2025-04-17 15:30:00', '阿里巴巴杭州总部-余杭区文一西路969号', 1, '技术面试，请准备算法题'),
(12, 6, 17, 6, '2025-04-18 09:30:00', '美团北京总部-朝阳区望京东路6号', 1, '后端开发岗位面试'),
(14, 8, 13, 4, '2025-04-19 14:00:00', '华为深圳总部-龙岗区坂田华为基地', 1, '嵌入式开发岗位面试');

-- -----------------------------------------------------
-- 11. Seed employment records
-- -----------------------------------------------------
INSERT INTO employment_records (student_id, student_name, company_id, company_name, position_id, position_name, employment_status, sign_date, start_date, salary) VALUES
(3, '王五', 1, '阿里巴巴集团', 3, '产品经理', 1, '2025-03-10 10:00:00', '2025-07-01 09:00:00', 32000.00),
(7, '周九', 2, '腾讯科技', 6, 'iOS开发工程师', 2, '2025-02-15 14:00:00', '2025-03-15 09:00:00', 28000.00);

-- -----------------------------------------------------
-- 12. Seed student guidance records
-- -----------------------------------------------------
INSERT INTO student_guidances (student_id, teacher_id, guidance_type, content, follow_up_status) VALUES
(1, 1, '就业指导', '针对张三同学的就业方向进行分析，建议重点关注前端开发岗位，同时提升算法能力。', 1),
(2, 1, '学业指导', '李四同学学习态度认真，建议在分布式系统方面深入学习。', 1),
(4, 2, '职业规划', '赵六同学对算法方向感兴趣，建议参加相关竞赛提升实践能力。', 0),
(5, 2, '考研指导', '钱七同学计划考研，已提供相关院校和专业建议。', 1),
(6, 3, '实习指导', '孙八同学需要准备暑期实习，建议提前准备简历和面试。', 0);

-- -----------------------------------------------------
-- 13. Seed guidance articles
-- -----------------------------------------------------
INSERT INTO guidances (title, category, content, cover_image, author_name, author_id, view_count, status) VALUES
('简历制作技巧大全', '简历指导', '本指南详细介绍了简历的制作方法，包括格式设计、内容撰写、常见错误等，帮助毕业生制作出优秀的求职简历。\n\n一、简历基本结构\n1. 个人信息：姓名、联系方式、邮箱\n2. 教育背景：学校、专业、学历、时间\n3. 技能特长：专业技能、语言能力\n4. 项目经验：项目名称、角色、成果\n5. 实习经历：公司、岗位、工作内容\n\n二、简历撰写要点\n1. 突出重点，与岗位匹配\n2. 量化成果，用数据说话\n3. 简洁明了，一页纸为宜\n4. 格式规范，无错别字', '/images/guide/resume.jpg', '王明教授', 1, 567, 1),
('面试常见问题及回答技巧', '面试指导', '汇总了面试中最常见的问题，并提供标准答案和答题技巧。\n\n一、自我介绍\n面试官您好，我是XXX，来自XX大学XX专业...\n\n二、为什么选择我们公司？\n我对贵公司的业务和发展非常认同...\n\n三、你的优缺点是什么？\n优点：认真负责、学习能力强...\n缺点：有时候过于追求完美...\n\n四、职业规划\n短期内希望能在岗位上快速成长...', '/images/guide/interview.jpg', '李华副教授', 2, 892, 1),
('职业规划指南', '职业发展', '帮助毕业生明确职业方向，制定长期职业发展计划。\n\n一、了解自己\n- 兴趣爱好\n- 性格特点\n- 专业技能\n\n二、了解行业\n- 行业发展趋势\n- 岗位需求分析\n- 薪资水平调研\n\n三、制定目标\n- 短期目标（1-3年）\n- 中期目标（3-5年）\n- 长期目标（5-10年）', '/images/guide/career.jpg', '张伟讲师', 3, 345, 1),
('互联网大厂求职攻略', '求职技巧', '详细介绍互联网大厂的求职流程和注意事项。\n\n一、网申技巧\n1. 完善个人信息\n2. 突出项目经历\n3. 认真回答开放性问题\n\n二、笔试准备\n1. 刷算法题\n2. 了解计算机基础\n3. 练习行测题\n\n三、面试经验\n1. 技术面试\n2. HR面试\n3. 案例分析', '/images/guide/tech.jpg', '王明教授', 1, 678, 1),
('考研VS就业如何选择', '职业选择', '帮助毕业生在考研和就业之间做出适合自己的选择。\n\n一、考研的优势\n- 提升学历层次\n- 深入专业学习\n- 扩展人脉资源\n\n二、就业的优势\n- 积累工作经验\n- 经济独立\n- 提前了解职场\n\n三、如何选择\n- 结合个人兴趣\n- 考虑家庭情况\n- 分析行业前景', '/images/guide/choice.jpg', '陈静副教授', 5, 456, 1);

-- -----------------------------------------------------
-- 14. Seed announcements
-- -----------------------------------------------------
INSERT INTO announcements (title, category, content, cover_image, author_name, author_type, author_id, is_top, view_count, status) VALUES
('关于举办2025年春季校园招聘会的通知', '招聘会通知', '各位同学：\n\n学校定于2025年4月20日在体育馆举办春季校园招聘会，届时将有阿里巴巴、腾讯、华为、百度、字节跳动等100+知名企业参加，提供岗位3000+，欢迎各年级同学积极参加。\n\n时间：2025年4月20日 9:00-17:00\n地点：学校体育馆\n\n注意事项：\n1. 请携带学生证入场\n2. 建议提前准备多份简历\n3. 着装得体，展现良好形象\n\n详情请关注就业信息网。', '/images/announcement/fair.jpg', '系统管理员', 'admin', 1, 1, 1234, 1),
('毕业生离校手续办理指南', '离校通知', '各位毕业生：\n\n毕业季即将来临，现将离校手续办理相关事项通知如下：\n\n一、办理时间\n2025年6月15日-6月30日\n\n二、办理流程\n1. 图书馆归还图书\n2. 财务处结清费用\n3. 宿舍退宿手续\n4. 档案转移登记\n5. 户口迁移办理\n\n三、注意事项\n请按时办理各项手续，如有疑问请联系学生处。', '/images/announcement/leave.jpg', '系统管理员', 'admin', 1, 0, 567, 1),
('就业奖学金申请通知', '奖学金通知', '各位同学：\n\n为鼓励优秀毕业生顺利就业，学校特设就业奖学金，现将申请事宜通知如下：\n\n一、奖励标准\n一等奖：5000元\n二等奖：3000元\n三等奖：1000元\n\n二、申请条件\n1. 已签订三方协议\n2. 签约单位为知名企业\n3. 在校期间无违纪记录\n\n三、申请时间\n即日起至2025年5月31日\n\n四、申请方式\n请登录就业系统在线申请', '/images/announcement/scholarship.jpg', '系统管理员', 'admin', 1, 0, 456, 1),
('2025届毕业生就业质量报告发布', '就业报告', '2025届毕业生就业质量报告已发布，主要数据如下：\n\n一、总体就业率：95.6%\n\n二、就业去向分布\n- 国有企业：25%\n- 民营企业：45%\n- 外资企业：15%\n- 升学深造：10%\n- 自主创业：5%\n\n三、平均薪资\n本科生：8500元/月\n硕士生：12000元/月\n\n详细报告请下载查看。', '/images/announcement/report.jpg', '系统管理员', 'admin', 1, 0, 789, 1),
('实习基地企业名单公布', '实习通知', '经学校审核，以下企业成为我校实习基地：\n\n互联网类：\n- 阿里巴巴\n- 腾讯\n- 字节跳动\n- 百度\n- 华为\n\n制造业类：\n- 比亚迪\n- 大疆\n- OPPO\n\n金融类：\n- 中国银行\n- 招商银行\n\n欢迎同学们选择实习基地企业进行实习。', '/images/announcement/intern.jpg', '系统管理员', 'admin', 1, 0, 345, 1);

-- -----------------------------------------------------
-- 15. Seed employment info records
-- -----------------------------------------------------
INSERT INTO employment_infos (title, info_type, content, cover_image, author_name, author_type, author_id, view_count, status) VALUES
('2025届毕业生就业指导手册', '就业指导', '本手册详细介绍了毕业生就业流程、注意事项、政策解读等内容，帮助毕业生顺利就业。\n\n目录：\n第一章 就业政策解读\n第二章 求职准备\n第三章 简历制作\n第四章 面试技巧\n第五章 签约注意事项\n第六章 档案户口办理', '/images/info/handbook.jpg', '王明教授', 'teacher', 1, 156, 1),
('春季校园招聘会企业名单', '招聘信息', '2025年春季校园招聘会参会企业名单：\n\n互联网企业：\n1. 阿里巴巴 - 展位A01\n2. 腾讯 - 展位A02\n3. 字节跳动 - 展位A03\n4. 百度 - 展位A04\n5. 华为 - 展位A05\n\n金融企业：\n1. 中国银行 - 展位B01\n2. 招商银行 - 展位B02\n\n制造业企业：\n1. 比亚迪 - 展位C01\n2. 大疆 - 展位C02', '/images/info/company-list.jpg', '系统管理员', 'admin', 1, 234, 1),
('暑期实习岗位汇总', '实习信息', '整理了近期各大企业的暑期实习岗位信息：\n\n阿里巴巴：\n- 技术实习生（研发、算法）\n- 产品实习生\n- 设计实习生\n\n腾讯：\n- 游戏开发实习生\n- 后端开发实习生\n- 产品运营实习生\n\n字节跳动：\n- 前端开发实习生\n- 算法实习生\n- 内容运营实习生\n\n申请截止时间：2025年5月31日', '/images/info/summer-intern.jpg', '李华副教授', 'teacher', 2, 89, 1),
('各行业薪资水平调研报告', '薪资报告', '2024年各行业应届生薪资水平调研：\n\n互联网行业：\n- 本科：8K-15K\n- 硕士：12K-20K\n\n金融行业：\n- 本科：6K-12K\n- 硕士：10K-18K\n\n制造业：\n- 本科：5K-10K\n- 硕士：8K-15K\n\n快消行业：\n- 本科：5K-8K\n- 硕士：8K-12K', '/images/info/salary.jpg', '张伟讲师', 'teacher', 3, 567, 1),
('公务员考试备考指南', '考公指南', '公务员考试备考全攻略：\n\n一、考试时间\n国考：每年11-12月\n省考：每年3-4月\n\n二、考试科目\n行测 + 申论\n\n三、备考建议\n1. 提前3-6个月开始准备\n2. 行测多刷题\n3. 申论多积累素材\n4. 关注时事政治', '/images/info/civil.jpg', '陈静副教授', 'teacher', 5, 345, 1);

-- -----------------------------------------------------
-- 16. Seed job fair records
-- -----------------------------------------------------
INSERT INTO job_fairs (title, description, location, fair_time, organizer, companies, status) VALUES
('2025年春季校园招聘会', '本次招聘会将有阿里巴巴、腾讯、华为、百度等100+知名企业参加，提供岗位3000+，欢迎同学们积极参加。', '学校体育馆', '2025-04-20 09:00:00', '就业指导中心', '[1,2,3,4,5,6,7,8,9,10]', 1),
('互联网行业专场招聘会', '本次招聘会专注于互联网行业，邀请字节跳动、美团、滴滴等知名互联网企业参加，提供技术、产品、运营等多种岗位。', '学校就业中心大厅', '2025-05-10 14:00:00', '信息科学与工程学院', '[3,5,6,10]', 1),
('制造业专场招聘会', '本次招聘会专注于制造业，邀请华为、比亚迪、大疆等知名制造企业参加。', '学校就业中心大厅', '2025-05-15 09:00:00', '机械工程学院', '[4]', 1);

-- -----------------------------------------------------
-- 17. Seed message records
-- -----------------------------------------------------
INSERT INTO messages (user_id, user_type, content, reply, reply_time, status) VALUES
(1, 'student', '请问企业实习需要准备哪些材料？', '实习需要准备个人简历、成绩单、相关证书等材料，具体要求请参考企业发布的招聘信息。建议提前准备好中英文简历。', '2025-03-10 15:30:00', 1),
(2, 'student', '如何申请就业奖学金？', '就业奖学金申请表已上传到系统，请下载填写后提交给就业指导中心。申请截止日期为5月31日。', '2025-03-11 09:20:00', 1),
(4, 'student', '请问校园招聘会在哪里举行？', '2025年春季招聘会在学校体育馆举行，时间是4月20日上午9点开始。建议提前到达，携带学生证入场。', '2025-03-12 14:15:00', 1),
(6, 'student', '三方协议签订流程是什么？', '三方协议签订流程：\n1. 与用人单位达成意向\n2. 在就业系统申请三方协议\n3. 用人单位盖章\n4. 学校盖章\n5. 各方留存一份', '2025-03-13 10:00:00', 1),
(8, 'student', '档案如何转移？', '档案转移流程：\n1. 确认档案接收单位\n2. 填写档案转移申请\n3. 学校邮寄档案\n\n详细流程请咨询学生处。', '2025-03-14 16:30:00', 1);

-- -----------------------------------------------------
-- 18. Seed community posts
-- -----------------------------------------------------
INSERT INTO posts (title, content, user_id, user_type, post_type, view_count, like_count, status) VALUES
('求职经验分享：我是如何拿到腾讯offer的', '分享一下我从准备简历到面试通过的整个过程，希望能对正在求职的同学有所帮助。\n\n一、准备阶段\n1. 算法刷题：LeetCode每天3道，坚持3个月\n2. 项目梳理：把简历上的项目都吃透\n3. 面经准备：收集岗位相关面试题\n\n二、面试过程\n1. 一面（技术面）：算法题+项目深挖\n2. 二面（技术面）：系统设计+场景题\n3. 三面（总监面）：职业规划+团队协作\n4. HR面：薪资谈判+入职时间\n\n三、心得体会\n保持自信，展现真实的自己最重要！', 3, 'student', '经验分享', 1567, 189, 1),
('互联网秋招攻略', '总结了自己参加秋招的经验教训，包括网申、笔试、面试各个环节的准备方法。\n\n一、网申技巧\n1. 完善个人信息\n2. 认真填写开放性问题\n3. 突出项目亮点\n\n二、笔试准备\n1. 算法：LeetCode Hot100\n2. 计算机基础：操作系统、网络、数据库\n3. 行测：逻辑推理、数量关系\n\n三、面试技巧\n1. 自我介绍要简洁有力\n2. 回答问题要有条理\n3. 展现学习能力\n\n祝大家都能拿到心仪的offer！', 4, 'student', '经验分享', 892, 123, 1),
('考研上岸经验帖', '分享一下我的考研经验，希望能帮到学弟学妹们。\n\n一、择校择专业\n根据自己的实力和目标选择合适的学校和专业。\n\n二、复习规划\n1. 数学：高数-线代-概率\n2. 英语：单词-阅读-作文\n3. 政治：肖四肖八\n4. 专业课：指定教材+真题\n\n三、心态调整\n考研是一场持久战，保持良好心态很重要！', 5, 'student', '考研经验', 678, 89, 1),
('实习面试常见问题汇总', '整理了一些实习面试中常见的问题，供大家参考。\n\n一、自我介绍\n请简单介绍一下自己\n\n二、项目经历\n介绍一下你简历上的项目\n项目中遇到的最大困难是什么\n\n三、技术问题\n熟悉哪些编程语言\n用过什么框架\n\n四、HR问题\n为什么选择我们公司\n你的职业规划是什么\n\n希望大家都能顺利通过面试！', 7, 'student', '面试经验', 456, 67, 1);

-- -----------------------------------------------------
-- 19. Seed interview feedback
-- -----------------------------------------------------
INSERT INTO interview_feedbacks (application_id, student_id, position_id, company_id, feedback_content, rating, feedback_time) VALUES
(1, 1, 1, 1, '张三同学面试表现良好，前端基础知识扎实，项目经验丰富。建议加强算法能力的训练，提升解决复杂问题的能力。综合评价：优秀', 4, '2025-03-20 16:00:00'),
(4, 2, 2, 1, '李四同学Java基础扎实，对Spring框架有深入了解。沟通表达清晰，团队协作意识强。建议加强对分布式系统的学习。综合评价：良好', 4, '2025-03-21 14:30:00'),
(6, 2, 7, 2, '面试官很专业，问题回答满意。李四同学对深度学习有一定了解，但实践经验还需加强。综合评价：中等', 3, '2025-03-22 10:00:00');

-- -----------------------------------------------------
-- 20. Seed system logs
-- -----------------------------------------------------
INSERT INTO system_logs (user_id, user_type, action, description, ip_address, status) VALUES
(1, 'student', '登录', '学生张三登录系统', '192.168.1.100', 1),
(1, 'student', '投递简历', '张三投递了前端开发工程师职位', '192.168.1.100', 1),
(2, 'student', '登录', '学生李四登录系统', '192.168.1.101', 1),
(1, 'admin', '发布公告', '管理员发布了招聘会通知', '192.168.1.50', 1),
(1, 'teacher', '发布指导', '王明教授发布了简历制作技巧指导', '192.168.1.60', 1),
(3, 'student', '修改简历', '王五修改了个人简历', '192.168.1.102', 1),
(4, 'student', '收藏职位', '赵六收藏了算法工程师职位', '192.168.1.103', 1),
(2, 'admin', '审核企业', '管理员审核通过了美团点评企业信息', '192.168.1.50', 1);

-- =====================================================
-- Seed initialization complete
-- =====================================================

-- Query table row counts
SELECT '数据初始化完成！统计信息如下：' AS message;
SELECT
    (SELECT COUNT(*) FROM colleges) AS college_count,
    (SELECT COUNT(*) FROM majors) AS major_count,
    (SELECT COUNT(*) FROM clazzes) AS class_count,
    (SELECT COUNT(*) FROM admins) AS admin_count,
    (SELECT COUNT(*) FROM teachers) AS teacher_count,
    (SELECT COUNT(*) FROM students) AS student_count,
    (SELECT COUNT(*) FROM companies) AS company_count,
    (SELECT COUNT(*) FROM positions) AS position_count,
    (SELECT COUNT(*) FROM applications) AS application_count,
    (SELECT COUNT(*) FROM interviews) AS interview_count,
    (SELECT COUNT(*) FROM employment_records) AS employment_record_count,
    (SELECT COUNT(*) FROM guidances) AS guidance_count,
    (SELECT COUNT(*) FROM announcements) AS announcement_count,
    (SELECT COUNT(*) FROM employment_infos) AS employment_info_count,
    (SELECT COUNT(*) FROM job_fairs) AS job_fair_count,
    (SELECT COUNT(*) FROM messages) AS message_count,
    (SELECT COUNT(*) FROM posts) AS post_count,
    (SELECT COUNT(*) FROM interview_feedbacks) AS feedback_count,
    (SELECT COUNT(*) FROM system_logs) AS log_count,
    (SELECT COUNT(*) FROM student_guidances) AS student_guidance_count;
