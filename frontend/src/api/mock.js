// Mock数据 - 与数据库字段完全一致
// 数据库字段使用下划线命名：author_name, cover_image, view_count 等

// 企业数据
export const mockCompanies = [
  {
    id: 1,
    company_name: '阿里巴巴',
    username: 'alibaba',
    contact_person: '张经理',
    phone: '0571-88888888',
    email: 'hr@alibaba.com',
    address: '杭州市余杭区',
    description: '阿里巴巴集团控股有限公司是全球领先的电子商务企业，业务覆盖电商、云计算、数字媒体等。',
    logo: 'https://logo.clearbit.com/alibaba.com',
    status: 1
  },
  {
    id: 2,
    company_name: '腾讯科技',
    username: 'tencent',
    contact_person: '李总监',
    phone: '0755-88888888',
    email: 'hr@tencent.com',
    address: '深圳市南山区',
    description: '深圳市腾讯计算机系统有限公司是中国领先的互联网企业，业务涵盖社交、游戏、金融等。',
    logo: 'https://logo.clearbit.com/tencent.com',
    status: 1
  },
  {
    id: 3,
    company_name: '字节跳动',
    username: 'bytedance',
    contact_person: '王经理',
    phone: '010-88888888',
    email: 'hr@bytedance.com',
    address: '北京市海淀区',
    description: '字节跳动是全球领先的互联网科技企业，旗下拥有抖音、今日头条等知名产品。',
    logo: 'https://logo.clearbit.com/bytedance.com',
    status: 1
  },
  {
    id: 4,
    company_name: '华为技术',
    username: 'huawei',
    contact_person: '赵总监',
    phone: '0755-28788888',
    email: 'hr@huawei.com',
    address: '深圳市龙岗区',
    description: '华为是全球领先的ICT基础设施和智能终端提供商。',
    logo: 'https://logo.clearbit.com/huawei.com',
    status: 1
  },
  {
    id: 5,
    company_name: '百度',
    username: 'baidu',
    contact_person: '孙经理',
    phone: '010-59928888',
    email: 'hr@baidu.com',
    address: '北京市海淀区',
    description: '百度是全球最大的中文搜索引擎公司，业务涵盖AI、云计算等领域。',
    logo: 'https://logo.clearbit.com/baidu.com',
    status: 1
  },
  {
    id: 6,
    company_name: '美团',
    username: 'meituan',
    contact_person: '周经理',
    phone: '010-88889999',
    email: 'hr@meituan.com',
    address: '北京市朝阳区',
    description: '美团是中国领先的生活服务电子商务平台。',
    logo: 'https://logo.clearbit.com/meituan.com',
    status: 1
  },
  {
    id: 7,
    company_name: '小米',
    username: 'xiaomi',
    contact_person: '吴经理',
    phone: '010-88887777',
    email: 'hr@xiaomi.com',
    address: '北京市海淀区',
    description: '小米是一家以智能手机、智能硬件和IoT平台为核心的互联网公司。',
    logo: 'https://logo.clearbit.com/xiaomi.com',
    status: 1
  },
  {
    id: 8,
    company_name: '网易',
    username: 'netease',
    contact_person: '郑经理',
    phone: '0571-88886666',
    email: 'hr@netease.com',
    address: '杭州市滨江区',
    description: '网易是中国领先的互联网技术公司。',
    logo: 'https://logo.clearbit.com/netease.com',
    status: 1
  }
]

// 职位数据
export const mockPositions = [
  {
    id: 1,
    company_id: 1,
    company_name: '阿里巴巴',
    position_name: '前端开发工程师',
    job_type: '全职',
    salary_min: 15000,
    salary_max: 25000,
    location: '杭州',
    requirements: '本科及以上，熟悉Vue/React框架，有3年以上前端开发经验',
    description: '负责公司Web前端开发工作，参与产品需求分析和技术方案设计。',
    recruit_num: 5,
    status: 1
  },
  {
    id: 2,
    company_id: 1,
    company_name: '阿里巴巴',
    position_name: '后端开发工程师',
    job_type: '全职',
    salary_min: 18000,
    salary_max: 30000,
    location: '杭州',
    requirements: '本科及以上，熟悉Java/Python，有Spring Boot框架经验',
    description: '负责公司后端服务开发工作，参与系统架构设计和优化。',
    recruit_num: 3,
    status: 1
  },
  {
    id: 3,
    company_id: 2,
    company_name: '腾讯科技',
    position_name: '游戏客户端开发',
    job_type: '全职',
    salary_min: 20000,
    salary_max: 40000,
    location: '深圳',
    requirements: '本科及以上，熟悉C++/Unreal引擎，有游戏开发经验',
    description: '负责游戏客户端开发，参与游戏核心系统设计和实现。',
    recruit_num: 5,
    status: 1
  },
  {
    id: 4,
    company_id: 3,
    company_name: '字节跳动',
    position_name: 'Android开发工程师',
    job_type: '全职',
    salary_min: 16000,
    salary_max: 28000,
    location: '北京',
    requirements: '本科及以上，熟悉Java/Kotlin，有Android开发经验',
    description: '负责Android客户端开发，参与应用性能优化和功能迭代。',
    recruit_num: 4,
    status: 1
  },
  {
    id: 5,
    company_id: 4,
    company_name: '华为技术',
    position_name: '嵌入式软件工程师',
    job_type: '全职',
    salary_min: 17000,
    salary_max: 30000,
    location: '深圳',
    requirements: '本科及以上，熟悉C语言，有嵌入式开发经验',
    description: '负责嵌入式软件开发和测试，参与硬件驱动开发。',
    recruit_num: 6,
    status: 1
  },
  // 实习职位
  {
    id: 6,
    company_id: 1,
    company_name: '阿里巴巴',
    position_name: '前端开发实习生',
    job_type: '实习',
    salary_min: 3000,
    salary_max: 5000,
    location: '杭州',
    requirements: '本科在读，熟悉HTML/CSS/JavaScript，有Vue/React经验优先',
    description: '负责公司Web前端开发工作，参与产品需求分析和技术方案设计。',
    recruit_num: 10,
    status: 1
  },
  {
    id: 7,
    company_id: 2,
    company_name: '腾讯科技',
    position_name: '运营实习生',
    job_type: '实习',
    salary_min: 2500,
    salary_max: 4000,
    location: '深圳',
    requirements: '本科在读，对互联网运营感兴趣，有较强的文字功底',
    description: '负责产品运营工作，包括内容编辑、活动策划、用户运营等。',
    recruit_num: 8,
    status: 1
  },
  {
    id: 8,
    company_id: 3,
    company_name: '字节跳动',
    position_name: 'UI设计实习生',
    job_type: '实习',
    salary_min: 3500,
    salary_max: 5500,
    location: '北京',
    requirements: '本科在读，美术设计相关专业，熟练使用PS/AI/Figma',
    description: '负责产品UI设计工作，参与设计规范制定。',
    recruit_num: 5,
    status: 1
  },
  // 兼职职位
  {
    id: 9,
    company_id: 4,
    company_name: '华为技术',
    position_name: '技术文档撰写(兼职)',
    job_type: '兼职',
    salary_min: 150,
    salary_max: 200,
    location: '深圳',
    requirements: '本科及以上，有技术文档撰写经验，熟悉技术写作规范',
    description: '负责技术文档的撰写和整理工作，按篇计费。',
    recruit_num: 3,
    status: 1
  },
  {
    id: 10,
    company_id: 5,
    company_name: '百度',
    position_name: '线上客服(兼职)',
    job_type: '兼职',
    salary_min: 120,
    salary_max: 150,
    location: '北京',
    requirements: '大专及以上，普通话标准，有客服经验优先',
    description: '负责线上客户咨询解答工作，可远程办公。',
    recruit_num: 10,
    status: 1
  },
  // 更多全职职位
  {
    id: 11,
    company_id: 6,
    company_name: '美团',
    position_name: 'Java开发工程师',
    job_type: '全职',
    salary_min: 18000,
    salary_max: 30000,
    location: '北京',
    requirements: '本科及以上，熟悉Java/Spring，有分布式系统经验优先',
    description: '负责后端服务开发，参与系统架构设计。',
    recruit_num: 8,
    status: 1
  },
  {
    id: 12,
    company_id: 7,
    company_name: '小米',
    position_name: 'Android开发工程师',
    job_type: '全职',
    salary_min: 18000,
    salary_max: 32000,
    location: '北京',
    requirements: '本科及以上，熟悉Kotlin/Java，有MIUI开发经验优先',
    description: '负责MIUI系统应用开发。',
    recruit_num: 6,
    status: 1
  },
  {
    id: 13,
    company_id: 8,
    company_name: '网易',
    position_name: '游戏开发工程师',
    job_type: '全职',
    salary_min: 20000,
    salary_max: 35000,
    location: '杭州',
    requirements: '本科及以上，熟悉Unity/C#，有游戏项目经验',
    description: '负责游戏客户端开发。',
    recruit_num: 10,
    status: 1
  }
]

// 就业指导数据（数据库字段名：author_name, cover_image, view_count, created_at）
export const mockGuidance = [
  {
    id: 1,
    title: '如何写出一份优秀的简历',
    category: '简历指导',
    content: '从零开始教你制作一份优秀的求职简历，包括格式设计、内容撰写、常见错误等。本文将详细介绍简历的基本结构、关键要素、排版技巧，以及如何根据不同岗位调整简历内容。',
    cover_image: 'https://images.unsplash.com/photo-1586281380349-632531db7ed4?w=800',
    author_name: '王教授',
    author_id: 1,
    view_count: 1234,
    status: 1,
    created_at: '2025-02-15T10:00:00'
  },
  {
    id: 2,
    title: '面试常见问题解答',
    category: '面试指导',
    content: '汇总了面试中最常见的问题，并提供标准答案和答题技巧。包括自我介绍、职业规划、优缺点分析、薪资谈判等内容，助你面试通关。',
    cover_image: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=800',
    author_name: '李副教授',
    author_id: 2,
    view_count: 2567,
    status: 1,
    created_at: '2025-02-16T10:00:00'
  },
  {
    id: 3,
    title: '职业规划指南',
    category: '职业规划',
    content: '帮助毕业生明确职业方向，制定长期职业发展计划。包括自我认知、行业分析、职业选择策略等内容，为你的职业生涯奠定基础。',
    cover_image: 'https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800',
    author_name: '张讲师',
    author_id: 3,
    view_count: 1890,
    status: 1,
    created_at: '2025-02-17T10:00:00'
  },
  {
    id: 4,
    title: '职场新人必备技能',
    category: '职业发展',
    content: '初入职场的新人需要掌握哪些技能？本文将从沟通能力、时间管理、团队协作、问题解决四个维度进行详细讲解。',
    cover_image: 'https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=800',
    author_name: '王教授',
    author_id: 1,
    view_count: 189,
    status: 1,
    created_at: '2025-02-18T10:00:00'
  },
  {
    id: 5,
    title: '互联网公司面试攻略',
    category: '面试指导',
    content: '详细介绍互联网大厂的面试流程，包括简历筛选、笔试、技术面试、HR面试等环节。分享阿里、腾讯、字节等公司的面试真题和解题思路。',
    cover_image: 'https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=800',
    author_name: '李副教授',
    author_id: 2,
    view_count: 356,
    status: 1,
    created_at: '2025-02-19T10:00:00'
  },
  {
    id: 6,
    title: 'Python面试题精讲',
    category: '面试指导',
    content: '汇总Python面试中的高频问题，包括基础语法、数据结构、面向对象、并发编程、Web开发等内容。每个问题都配有详细解答和代码示例。',
    cover_image: 'https://images.unsplash.com/photo-1526379095098-d400fd0bf935?w=800',
    author_name: '王教授',
    author_id: 1,
    view_count: 512,
    status: 1,
    created_at: '2025-02-20T10:00:00'
  }
]

// 公告数据（数据库字段名：author_name, cover_image, view_count, created_at）
export const mockAnnouncements = [
  {
    id: 1,
    title: '2025年春季校园招聘会通知',
    category: '招聘信息',
    content: '学校定于2025年4月15日在体育馆举办春季招聘会，届时将有阿里巴巴、腾讯、华为、百度等50+知名企业参加，提供岗位1000+。欢迎各年级学生积极参加。',
    cover_image: 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800',
    author_name: '系统管理员',
    author_id: 1,
    view_count: 3456,
    status: 1,
    created_at: '2025-03-01T10:00:00'
  },
  {
    id: 2,
    title: '毕业生离校手续办理指南',
    category: '办事指南',
    content: '详细说明毕业生离校前需要办理的各项手续，包括档案转移、户口迁移、党团关系转接、图书归还、宿舍退宿等。',
    cover_image: 'https://images.unsplash.com/photo-1450101499163-c8848c66ca85?w=800',
    author_name: '系统管理员',
    author_id: 1,
    view_count: 2345,
    status: 1,
    created_at: '2025-03-02T10:00:00'
  },
  {
    id: 3,
    title: '就业奖学金申请通知',
    category: '奖学金',
    content: '为鼓励优秀毕业生顺利就业，学校特设就业奖学金。一等奖5000元，二等奖3000元，三等奖1000元。符合条件的同学请在规定时间内提交申请材料。',
    cover_image: 'https://images.unsplash.com/photo-1554224155-8d04cb21cd6c?w=800',
    author_name: '系统管理员',
    author_id: 1,
    view_count: 1890,
    status: 1,
    created_at: '2025-03-03T10:00:00'
  },
  {
    id: 4,
    title: '2025届毕业生就业意向调查通知',
    category: '调查通知',
    content: '为更好地了解毕业生就业意向，做好就业指导服务工作，现面向2025届毕业生开展就业意向调查。请同学们认真填写调查问卷，截止时间为2025年3月31日。',
    cover_image: 'https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800',
    author_name: '系统管理员',
    author_id: 1,
    view_count: 234,
    status: 1,
    created_at: '2025-03-04T10:00:00'
  },
  {
    id: 5,
    title: '关于2025年暑期实习推荐的通知',
    category: '实习通知',
    content: '学校与多家知名企业合作，为同学们提供暑期实习机会。包括阿里巴巴、腾讯、字节跳动、华为等公司的实习岗位。有意向的同学请在系统内提交申请。',
    cover_image: 'https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=800',
    author_name: '系统管理员',
    author_id: 1,
    view_count: 456,
    status: 1,
    created_at: '2025-03-05T10:00:00'
  },
  {
    id: 6,
    title: '公务员考试备考指导讲座通知',
    category: '讲座通知',
    content: '学校就业指导中心将举办公务员考试备考指导讲座，邀请资深讲师讲解考试重点、备考策略。讲座时间：2025年3月20日14:00，地点：学术报告厅。',
    cover_image: 'https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=800',
    author_name: '系统管理员',
    author_id: 1,
    view_count: 189,
    status: 1,
    created_at: '2025-03-06T10:00:00'
  },
  {
    id: 7,
    title: '高校毕业生就业创业政策解读',
    category: '政策解读',
    content: '详细解读国家和地方高校毕业生就业创业优惠政策，包括税收减免、创业补贴、社保补贴、住房补贴等内容。',
    cover_image: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=800',
    author_name: '系统管理员',
    author_id: 1,
    view_count: 567,
    status: 1,
    created_at: '2025-03-07T10:00:00'
  }
]

// 学生数据
export const mockStudents = [
  {
    id: 1,
    student_id: '2024001',
    name: '张三',
    gender: '男',
    phone: '13800138000',
    email: 'zhangsan@example.com',
    major: '计算机科学与技术',
    grade: '2024级',
    class: '计科1班',
    college: '信息学院',
    status: 1
  },
  {
    id: 2,
    student_id: '2024002',
    name: '李四',
    gender: '女',
    phone: '13800138001',
    email: 'lisi@example.com',
    major: '软件工程',
    grade: '2024级',
    class: '软工1班',
    college: '信息学院',
    status: 1
  },
  {
    id: 3,
    student_id: '2024003',
    name: '王五',
    gender: '男',
    phone: '13800138002',
    email: 'wangwu@example.com',
    major: '数据科学',
    grade: '2024级',
    class: '数据科学1班',
    college: '信息学院',
    status: 2
  }
]

// 教师数据
export const mockTeachers = [
  {
    id: 1,
    username: 'teacher1',
    name: '王教授',
    phone: '010-12345679',
    email: 'wang@school.edu',
    college: '信息学院',
    title: '教授'
  },
  {
    id: 2,
    username: 'teacher2',
    name: '李副教授',
    phone: '010-12345680',
    email: 'li@school.edu',
    college: '信息学院',
    title: '副教授'
  },
  {
    id: 3,
    username: 'teacher3',
    name: '张讲师',
    phone: '010-12345681',
    email: 'zhang@school.edu',
    college: '商学院',
    title: '讲师'
  }
]

// 统计数据
export const mockStatistics = {
  students: 6,
  companies: 8,
  teachers: 3,
  jobs: 13,
  applications: 0,
  employedRate: 17
}
