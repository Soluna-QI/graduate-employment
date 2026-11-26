# 毕业生就业管理系统 - 部署说明

## 系统概述

毕业生就业管理系统是一个基于 Spring Boot 3.3.0 + Vue.js 3 的全栈应用，为高校毕业生就业管理提供一站式解决方案。

## 技术栈

- **后端**: Spring Boot 3.3.0 + JPA + MySQL
- **前端**: Vue.js 3 + Vite + Element Plus
- **数据库**: MySQL 8.0+
- **JDK**: Java 21

---

## 一、环境准备

### 1.1 必需软件

| 软件 | 版本 | 说明 |
|------|------|------|
| JDK | 21+ | Java运行环境 |
| MySQL | 8.0+ | 数据库 |
| Node.js | 18+ | 前端构建（可选） |

### 1.2 检查环境

```bash
# 检查Java版本
java -version

# 检查MySQL
mysql --version
```

---

## 二、数据库配置

### 2.1 创建数据库

```bash
# 登录MySQL
mysql -u root -p

# 执行初始化脚本
source /path/to/init-mysql.sql
```

或者手动创建：

```sql
CREATE DATABASE IF NOT EXISTS employment_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

### 2.2 执行执行初始化脚本

初始化脚本位于 `src/main/resources/init-mysql.sql`，包含：

- 20张数据表结构
- 完整的测试数据
- 索引和外键约束

```bash
mysql -u root -p < src/main/resources/init-mysql.sql
```

---

## 三、配置文件说明

### 3.1 application.yml 配置

配置文件位于 `src/main/resources/application.yml`：

```yaml
server:
  port: 8080                    # 服务端口

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/employment_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root              # 数据库用户名
    password: root              # 数据库密码（请修改为实际密码）
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update          # 自动更新表结构
    show-sql: true              # 显示SQL语句
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect
```

### 3.2 修改配置

请根据实际环境修改以下配置：

1. **数据库连接**: 修改 `url`、`username`、`password`
2. **服务端口**: 修改 `server.port`（默认8080）

---

## 四、启动服务

### 4.1 直接运行JAR包

```bash
# 前台运行（可看到日志输出）
java -jar graduate-employment-system-1.0.0.jar

# 后台运行
nohup java -jar graduate-employment-system-1.0.0.jar > app.log 2>&1 &

# 指定配置文件运行
java -jar graduate-employment-system-1.0.0.jar --spring.config.location=application.yml
```

### 4.2 自定义JVM参数

```bash
# 设置内存参数
java -Xms512m -Xmx1024m -jar graduate-employment-system-1.0.0.jar

# 设置时区
java -Duser.timezone=Asia/Shanghai -jar graduate-employment-system-1.0.0.jar
```

### 4.3 通过环境变量配置

```bash
# Linux/Mac
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=employment_system
export DB_USER=root
export DB_PASSWORD=your_password

java -jar graduate-employment-system-1.0.0.jar
```

---

## 五、验证部署

### 5.1 检查服务状态

```bash
# 检查端口
curl http://localhost:8080/api/students

# 或使用浏览器访问
http://localhost:8080/api/students
```

### 5.2 API 接口列表

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/students` | GET | 学生列表 |
| `/api/students/{id}` | GET | 学生详情 |
| `/api/companies` | GET | 企业列表 |
| `/api/positions` | GET | 职位列表 |
| `/api/applications` | GET | 投递记录 |
| `/api/interviews` | GET | 面试记录 |
| `/api/announcements` | GET | 公告列表 |
| `/api/guidances` | GET | 指导信息 |
| `/api/job-fairs` | GET | 招聘会列表 |

---

## 六、测试账号

系统预置了以下测试账号：

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员 |
| 教师 | teacher001 | teacher123 | 信息学院教师 |
| 教师 | teacher002 | teacher123 | 信息学院教师 |
| 学生 | 2024001001 | 123456 | 计算机专业学生 |
| 学生 | 2024001002 | 123456 | 计算机专业学生 |
| 学生 | 2024001003 | 123456 | 软件工程专业学生 |
| 企业 | alibaba | 123456 | 阿里巴巴 |
| 企业 | tencent | 123456 | 腾讯科技 |

---

## 七、测试数据统计

初始化脚本包含以下测试数据：

| 数据类型 | 数量 |
|----------|------|
| 学院 | 5 |
| 专业 | 12 |
| 班级 | 7 |
| 管理员 | 1 |
| 教师 | 5 |
| 学生 | 12 |
| 企业 | 10 |
| 职位 | 25 |
| 投递记录 | 18 |
| 面试记录 | 5 |
| 就业记录 | 2 |
| 指导信息 | 5 |
| 公告 | 5 |
| 就业信息 | 5 |
| 招聘会 | 3 |
| 留言 | 5 |
| 帖子 | 4 |
| 系统日志 | 8 |

---

## 八、常见问题

### 8.1 端口被占用

```bash
# 查看端口占用
lsof -i:8080

# 杀掉进程
kill -9 <PID>
```

### 8.2 数据库连接失败

1. 检查MySQL服务是否启动
2. 检查用户名密码是否正确
3. 检查数据库是否存在
4. 检查防火墙设置

### 8.3 内存不足

```bash
# 调整JVM内存参数
java -Xms256m -Xmx512m -jar graduate-employment-system-1.0.0.jar
```

---

## 九、文件结构

```
backend/
├── target/
│   └── graduate-employment-system-1.0.0.jar   # 可执行JAR包
├── src/main/resources/
│   ├── application.yml                         # 配置文件
│   └── init-mysql.sql                          # 数据库数据库初始化脚本
└── pom.xml                                     # Maven配置
```

---

## 十、技术支持

如有问题，请联系开发团队。

---

**祝您部署顺利！**
