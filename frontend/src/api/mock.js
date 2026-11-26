// Full relational mock dataset & localStorage-backed stateful fallback store
// Note: passwords in `DEMO_PASSWORDS` are kept separate from user objects returned to UI.

const STORAGE_KEY = 'ges_mock_db_v1'

const initialSeed = {
  colleges: [
    { id: 1, name: '计算机科学与技术学院', code: 'CS', description: '培养软件工程、人工智能、大数据等领域复合型技术人才', dean: '陈明哲教授', phone: '010-82317001', status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 2, name: '经济管理学院', code: 'EM', description: '培养金融科技、国际贸易与现代企业管理人才', dean: '林致远教授', phone: '010-82317002', status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 3, name: '电子信息工程学院', code: 'EE', description: '专注于通信工程、嵌入式系统与集成电路设计方向', dean: '周海涛教授', phone: '010-82317003', status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 4, name: '外国语学院', code: 'FL', description: '培养具备跨文化沟通能力的商务英语与翻译专业人才', dean: '苏雅雯教授', phone: '010-82317004', status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 5, name: '机械与智能制造学院', code: 'ME', description: '聚焦工业机器人、新能源汽车与智能装备研发', dean: '韩志强教授', phone: '010-82317005', status: 1, create_time: '2025-09-01T08:00:00' }
  ],
  majors: [
    { id: 1, college_id: 1, college_name: '计算机科学与技术学院', name: '计算机科学与技术', code: '080901', degree: '工学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 2, college_id: 1, college_name: '计算机科学与技术学院', name: '软件工程', code: '080902', degree: '工学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 3, college_id: 1, college_name: '计算机科学与技术学院', name: '数据科学与大数据技术', code: '080910T', degree: '工学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 4, college_id: 1, college_name: '计算机科学与技术学院', name: '人工智能', code: '080717T', degree: '工学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 5, college_id: 2, college_name: '经济管理学院', name: '金融学', code: '020301K', degree: '经济学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 6, college_id: 2, college_name: '经济管理学院', name: '市场营销', code: '120202', degree: '管理学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 7, college_id: 3, college_name: '电子信息工程学院', name: '通信工程', code: '080703', degree: '工学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 8, college_id: 4, college_name: '外国语学院', name: '商务英语', code: '050262', degree: '文学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 9, college_id: 5, college_name: '机械与智能制造学院', name: '机械设计制造及其自动化', code: '080202', degree: '工学学士', duration: 4, status: 1, create_time: '2025-09-01T08:00:00' }
  ],
  classes: [
    { id: 1, major_id: 1, major_name: '计算机科学与技术', name: '计科2201班', code: 'CS2201', grade: '2022级', headTeacher: '李明教师', studentCount: 34, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 2, major_id: 1, major_name: '计算机科学与技术', name: '计科2202班', code: 'CS2202', grade: '2022级', headTeacher: '李明教师', studentCount: 32, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 3, major_id: 2, major_name: '软件工程', name: '软件2201班', code: 'SE2201', grade: '2022级', headTeacher: '王静教师', studentCount: 36, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 4, major_id: 3, major_name: '数据科学与大数据技术', name: '数科2201班', code: 'DS2201', grade: '2022级', headTeacher: '李明教师', studentCount: 30, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 5, major_id: 5, major_name: '金融学', name: '金融2201班', code: 'FIN2201', grade: '2022级', headTeacher: '周文博教师', studentCount: 38, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 6, major_id: 6, major_name: '市场营销', name: '营销2201班', code: 'MKT2201', grade: '2022级', headTeacher: '周文博教师', studentCount: 35, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 7, major_id: 7, major_name: '通信工程', name: '通信2201班', code: 'CE2201', grade: '2022级', headTeacher: '张敏教师', studentCount: 33, status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 8, major_id: 8, major_name: '商务英语', name: '商英2201班', code: 'BE2201', grade: '2022级', headTeacher: '刘婷教师', studentCount: 28, status: 1, create_time: '2025-09-01T08:00:00' }
  ],
  admins: [
    { id: 1, username: 'admin', name: '系统管理员', phone: '13800138000', email: 'admin@university.edu.cn', status: 1, create_time: '2025-09-01T08:00:00' }
  ],
  teachers: [
    { id: 1, username: 'teacher1', name: '李明', department: '学生就业指导中心', college_id: 1, college_name: '计算机科学与技术学院', major_id: 1, major_name: '计算机科学与技术', phone: '13900139001', email: 'liming@university.edu.cn', status: 1, create_time: '2025-09-01T08:00:00' },
    { id: 2, username: 'teacher2', name: '王静', department: '计算机科学与技术学院', college_id: 1, college_name: '计算机科学与技术学院', major_id: 2, major_name: '软件工程', phone: '13900139002', email: 'wangjing@university.edu.cn', status: 1, create_time: '2025-09-02T08:00:00' },
    { id: 3, username: 'teacher3', name: '周文博', department: '经济管理学院', college_id: 2, college_name: '经济管理学院', major_id: 5, major_name: '金融学', phone: '13900139003', email: 'zhouwb@university.edu.cn', status: 1, create_time: '2025-09-03T08:00:00' }
  ],
  students: [
    { id: 1, student_id: '2024001', name: '张三', gender: '男', phone: '13800138001', email: 'zhangsan@stu.edu.cn', college: '计算机科学与技术学院', college_id: 1, major: '计算机科学与技术', major_id: 1, grade: '2024届', class: '计科2201班', class_id: 1, resume: '张三_全栈开发工程师简历.pdf', status: 1, create_time: '2025-09-10T09:00:00' },
    { id: 2, student_id: '2024002', name: '李四', gender: '女', phone: '13800138002', email: 'lisi@stu.edu.cn', college: '计算机科学与技术学院', college_id: 1, major: '软件工程', major_id: 2, grade: '2024届', class: '软件2201班', class_id: 3, resume: '李四_Java后端开发简历.pdf', status: 2, create_time: '2025-09-10T09:10:00' },
    { id: 3, student_id: '2024003', name: '王五', gender: '男', phone: '13800138003', email: 'wangwu@stu.edu.cn', college: '计算机科学与技术学院', college_id: 1, major: '数据科学与大数据技术', major_id: 3, grade: '2024届', class: '数科2201班', class_id: 4, resume: '王五_数据分析与算法简历.pdf', status: 2, create_time: '2025-09-10T09:20:00' },
    { id: 4, student_id: '2024004', name: '赵六', gender: '女', phone: '13800138004', email: 'zhaoliu@stu.edu.cn', college: '经济管理学院', college_id: 2, major: '金融学', major_id: 5, grade: '2024届', class: '金融2201班', class_id: 5, resume: '赵六_证券量化研究简历.pdf', status: 2, create_time: '2025-09-10T09:30:00' },
    { id: 5, student_id: '2024005', name: '钱七', gender: '男', phone: '13800138005', email: 'qianqi@stu.edu.cn', college: '经济管理学院', college_id: 2, major: '市场营销', major_id: 6, grade: '2024届', class: '营销2201班', class_id: 6, resume: '钱七_品牌增长运营简历.pdf', status: 1, create_time: '2025-09-10T09:40:00' },
    { id: 6, student_id: '2024006', name: '孙八', gender: '女', phone: '13800138006', email: 'sunba@stu.edu.cn', college: '电子信息工程学院', college_id: 3, major: '通信工程', major_id: 7, grade: '2024届', class: '通信2201班', class_id: 7, resume: '孙八_嵌入式系统开发简历.pdf', status: 2, create_time: '2025-09-10T09:50:00' },
    { id: 7, student_id: '2024007', name: '周九', gender: '男', phone: '13800138007', email: 'zhoujiu@stu.edu.cn', college: '计算机科学与技术学院', college_id: 1, major: '人工智能', major_id: 4, grade: '2024届', class: '计科2202班', class_id: 2, resume: '周九_大模型应用开发简历.pdf', status: 3, create_time: '2025-09-11T09:00:00' },
    { id: 8, student_id: '2024008', name: '吴十', gender: '女', phone: '13800138008', email: 'wushi@stu.edu.cn', college: '外国语学院', college_id: 4, major: '商务英语', major_id: 8, grade: '2024届', class: '商英2201班', class_id: 8, resume: '吴十_跨境电商运营简历.pdf', status: 2, create_time: '2025-09-11T09:10:00' },
    { id: 9, student_id: '2024009', name: '林晨', gender: '男', phone: '13800138009', email: 'linchen@stu.edu.cn', college: '机械与智能制造学院', college_id: 5, major: '机械设计制造及其自动化', major_id: 9, grade: '2024届', class: '计科2201班', class_id: 1, resume: '林晨_工业自动化控制简历.pdf', status: 1, create_time: '2025-09-11T09:20:00' },
    { id: 10, student_id: '2024010', name: '陈雨桐', gender: '女', phone: '13800138010', email: 'chenyt@stu.edu.cn', college: '计算机科学与技术学院', college_id: 1, major: '软件工程', major_id: 2, grade: '2024届', class: '软件2201班', class_id: 3, resume: '陈雨桐_前端架构设计简历.pdf', status: 2, create_time: '2025-09-11T09:30:00' },
    { id: 11, student_id: '2024011', name: '黄子涵', gender: '男', phone: '13800138011', email: 'huangzh@stu.edu.cn', college: '经济管理学院', college_id: 2, major: '金融学', major_id: 5, grade: '2024届', class: '金融2201班', class_id: 5, resume: '黄子涵_商业分析实习简历.pdf', status: 1, create_time: '2025-09-11T09:40:00' },
    { id: 12, student_id: '2024012', name: '徐佳怡', gender: '女', phone: '13800138012', email: 'xujy@stu.edu.cn', college: '外国语学院', college_id: 4, major: '商务英语', major_id: 8, grade: '2024届', class: '商英2201班', class_id: 8, resume: '徐佳怡_涉外人力专员简历.pdf', status: 4, create_time: '2025-09-11T09:50:00' }
  ],
  companies: [
    { id: 1, company_name: '星云智创科技有限公司', username: 'alibaba', contact_person: '王经理', phone: '13911110001', email: 'hr@xingyun.com', address: '北京市海淀区中关村软件园二期8号楼', description: '国家级高新技术企业，专注于云计算平台与企业级AI中间件研发，校招培养体系完善。', business_license: '91110108MA01XY012A', audit_status: 1, audit_remark: '营业执照及校招资质核验通过', status: 1, create_time: '2025-09-05T10:00:00' },
    { id: 2, company_name: '字节跃动信息科技有限公司', username: 'bytedance', contact_person: '张经理', phone: '13911110002', email: 'campus@bytedance-demo.com', address: '北京市海淀区知春路甲48号', description: '全球化内容与技术服务平台，面向应届毕业生开放研发、算法、产品等核心岗位。', business_license: '91110108MA02BD023B', audit_status: 1, audit_remark: '资质齐全，准予入驻', status: 1, create_time: '2025-09-06T10:00:00' },
    { id: 3, company_name: '腾讯云计算（深圳）有限公司', username: 'tencent', contact_person: '李总监', phone: '13911110003', email: 'campus@tencent-demo.com', address: '深圳市南山区高新科技园腾飞大厦', description: '聚焦音视频、数据库与云原生基础设施的校招雇主企业。', business_license: '91440300MA03TX034C', audit_status: 1, audit_remark: '通过审核', status: 1, create_time: '2025-09-07T10:00:00' },
    { id: 4, company_name: '东方证券股份有限公司', username: 'dfzq', contact_person: '刘主管', phone: '13911110004', email: 'hr@dfzq-demo.com', address: '上海市黄浦区中山南路119号', description: '综合类上市证券公司，提供金融科技研发与投研管培生项目。', business_license: '91310000MA04DF045D', audit_status: 1, audit_remark: '通过审核', status: 1, create_time: '2025-09-08T10:00:00' },
    { id: 5, company_name: '蔚来智能制造研究院', username: 'nio', contact_person: '赵工程师', phone: '13911110005', email: 'talent@nio-demo.com', address: '上海市嘉定区安亭镇博园路', description: '新能源智能汽车研发企业，常年招聘嵌入式软件与智能制造工程毕业生。', business_license: '91310114MA05NI056E', audit_status: 1, audit_remark: '通过审核', status: 1, create_time: '2025-09-09T10:00:00' },
    { id: 6, company_name: '启航在线教育科技有限公司', username: 'qihang_edu', contact_person: '陈老师', phone: '13911110006', email: 'hr@qihang-demo.com', address: '杭州市滨江区江南大道3850号', description: '专注于高校编程实训与职业教育的数字教育平台。', business_license: '91330108MA06QH067F', audit_status: 1, audit_remark: '通过审核', status: 1, create_time: '2025-09-10T10:00:00' },
    { id: 7, company_name: '数脉医疗数据有限公司', username: 'meddata', contact_person: '孙经理', phone: '13911110007', email: 'hr@shumai-demo.com', address: '成都市高新区天府软件园E区', description: '医学影像与临床数据智能分析企业，招聘后端与数据分析工程师。', business_license: '91510100MA07MD078G', audit_status: 0, audit_remark: '', status: 1, create_time: '2026-03-01T14:20:00' },
    { id: 8, company_name: '海风跨境贸易集团有限公司', username: 'seabreeze', contact_person: '周总监', phone: '13911110008', email: 'recruit@seabreeze-demo.com', address: '广州市天河区珠江新城保利中心', description: '跨境电商与全球供应链企业，急需商务英语及国际贸易方向应届生。', business_license: '91440101MA08SB089H', audit_status: 0, audit_remark: '', status: 1, create_time: '2026-03-02T09:15:00' }
  ],
  positions: [
    { id: 1, company_id: 1, company_name: '星云智创科技有限公司', position_name: 'Java后端开发工程师（2026校招）', job_type: '全职', salary_min: 14000, salary_max: 22000, location: '北京', recruit_num: 12, status: 1, requirements: '1. 本科及以上学历，计算机或软件工程相关专业；\n2. 熟悉Java、Spring Boot 3、MySQL及Redis；\n3. 具备良好的编码规范与问题排查能力。', description: '参与云原生微服务平台核心模块设计、开发与性能调优，配有一对一资深导师带教。', create_time: '2026-02-10T10:00:00' },
    { id: 2, company_id: 1, company_name: '星云智创科技有限公司', position_name: 'Vue3前端开发工程师', job_type: '全职', salary_min: 12000, salary_max: 19000, location: '北京', recruit_num: 8, status: 1, requirements: '1. 熟练掌握Vue 3、JavaScript/TypeScript及Vite构建工具；\n2. 熟悉ECharts数据可视化或Canvas开发；\n3. 注重交互细节与页面性能。', description: '负责企业级控制台、招聘管理大屏与低代码配置平台的前端研发与组件沉淀。', create_time: '2026-02-11T10:00:00' },
    { id: 3, company_id: 1, company_name: '星云智创科技有限公司', position_name: '软件开发实习生（可转正）', job_type: '实习', salary_min: 3500, salary_max: 4800, location: '北京', recruit_num: 15, status: 1, requirements: '1. 在校大三、大四或研二学生，每周出勤不少于4天；\n2. 具备前后端任意一项项目经验。', description: '进入核心研发敏捷小组参与日常迭代，表现优异者可直接发放秋招/春招正式Offer。', create_time: '2026-02-12T10:00:00' },
    { id: 4, company_id: 2, company_name: '字节跃动信息科技有限公司', position_name: '数据分析与商业策略工程师', job_type: '全职', salary_min: 16000, salary_max: 25000, location: '北京', recruit_num: 6, status: 1, requirements: '1. 统计学、数据科学或计算机相关专业；\n2. 精通SQL、Python数据处理与A/B实验分析；\n3. 具备敏锐的业务洞察力。', description: '负责核心增长链路指标体系建设、流量归因分析及推荐策略效果评估。', create_time: '2026-02-14T10:00:00' },
    { id: 5, company_id: 2, company_name: '字节跃动信息科技有限公司', position_name: 'AI应用算法研发工程师', job_type: '全职', salary_min: 22000, salary_max: 35000, location: '北京', recruit_num: 5, status: 1, requirements: '1. 熟悉深度学习、RAG检索增强与Prompt工程；\n2. 熟练使用PyTorch，有实际NLP或搜索系统项目经历。', description: '打造智能招聘匹配引擎与简历结构化解析大模型服务，持续提升人岗匹配准确率。', create_time: '2026-02-15T10:00:00' },
    { id: 6, company_id: 3, company_name: '腾讯云计算（深圳）有限公司', position_name: '云原生开发工程师（Go/Java）', job_type: '全职', salary_min: 18000, salary_max: 28000, location: '深圳', recruit_num: 10, status: 1, requirements: '1. 计算机基础扎实，熟悉操作系统、网络协议与数据结构；\n2. 了解Docker/Kubernetes容器编排优先。', description: '参与腾讯云容器服务与Serverless管控面高可用架构研发。', create_time: '2026-02-16T10:00:00' },
    { id: 7, company_id: 3, company_name: '腾讯云计算（深圳）有限公司', position_name: '安全测试实习生', job_type: '实习', salary_min: 4000, salary_max: 6000, location: '深圳', recruit_num: 6, status: 1, requirements: '1. 了解常见Web安全漏洞与渗透测试流程；\n2. 熟悉Python或Java脚本编写。', description: '协助完成云产品安全基线审计、自动化测试脚本维护及漏洞复现验证。', create_time: '2026-02-17T10:00:00' },
    { id: 8, company_id: 4, company_name: '东方证券股份有限公司', position_name: '金融科技开发专员', job_type: '全职', salary_min: 13000, salary_max: 19000, location: '上海', recruit_num: 8, status: 1, requirements: '1. 计算机、金融工程相关专业；\n2. 熟悉Java/Python与关系型数据库，对证券交易清算业务有兴趣。', description: '参与财富管理APP后台服务与量化投研数据平台建设，享完善金融行业福利体系。', create_time: '2026-02-18T10:00:00' },
    { id: 9, company_id: 4, company_name: '东方证券股份有限公司', position_name: '投行与风险控制管培生', job_type: '金融类', salary_min: 10000, salary_max: 16000, location: '上海', recruit_num: 6, status: 1, requirements: '1. 金融学、经济学、财务管理等相关专业；\n2. 具备良好的财报分析、行业研究与文字表达能力。', description: '分阶段在投研、风控与机构业务部门轮岗培养，助力快速成长为金融业务骨干。', create_time: '2026-02-19T10:00:00' },
    { id: 10, company_id: 5, company_name: '蔚来智能制造研究院', position_name: '嵌入式软件开发工程师（C/C++）', job_type: '技术类', salary_min: 15000, salary_max: 24000, location: '上海', recruit_num: 10, status: 1, requirements: '1. 电子信息、通信、机械电子等相关专业；\n2. 熟悉C/C++、RTOS或Linux驱动开发，了解CAN总线协议。', description: '负责智能座舱控制器与车联网网关模块的底层软件研发和硬件联合调试。', create_time: '2026-02-20T10:00:00' },
    { id: 11, company_id: 6, company_name: '启航在线教育科技有限公司', position_name: '高校技术实训讲师', job_type: '教育类', salary_min: 8000, salary_max: 13000, location: '杭州', recruit_num: 5, status: 1, requirements: '1. 热爱教育事业，表达清晰且富有感染力；\n2. 熟悉Java Web或前端全栈项目教学。', description: '承担面向高校毕业生的实战课程授课、项目辅导及就业模拟面试工作。', create_time: '2026-02-21T10:00:00' },
    { id: 12, company_id: 6, company_name: '启航在线教育科技有限公司', position_name: '校园推广兼职大使', job_type: '兼职', salary_min: 2500, salary_max: 4500, location: '杭州', recruit_num: 20, status: 1, requirements: '1. 校内社团骨干或班干部优先，善于线上线下沟通；\n2. 时间灵活，认真负责。', description: '负责校内宣讲会统筹、校园社群运营与招聘活动宣传物料派发。', create_time: '2026-02-22T10:00:00' },
    { id: 13, company_id: 2, company_name: '字节跃动信息科技有限公司', position_name: '品牌增长与市场运营专员', job_type: '市场类', salary_min: 9000, salary_max: 14000, location: '北京', recruit_num: 7, status: 1, requirements: '1. 市场营销、新闻传播或管理类专业优先；\n2. 熟悉新媒体内容运营与用户增长裂变活动策划。', description: '负责校园品牌活动策划、短视频内容矩阵运营与转化漏斗优化。', create_time: '2026-02-23T10:00:00' },
    { id: 14, company_id: 1, company_name: '星云智创科技有限公司', position_name: '人力资源与行政管培生', job_type: '行政类', salary_min: 6500, salary_max: 9500, location: '北京', recruit_num: 4, status: 1, requirements: '1. 沟通协调能力强，熟练使用Office及各类效率协作工具；\n2. 有校园招聘或社团管理经验优先。', description: '参与校园招聘统筹、员工关系维护与公司企业文化活动组织执行。', create_time: '2026-02-24T10:00:00' }
  ],
  applications: [
    { id: 1, student_id: 1, student_name: '张三', student_gender: '男', student_phone: '13800138001', student_email: 'zhangsan@stu.edu.cn', student_college: '计算机科学与技术学院', student_major: '计算机科学与技术', student_grade: '2022级', student_class: '计科2201班', position_id: 1, position_name: 'Java后端开发工程师（2026校招）', company_id: 1, company_name: '星云智创科技有限公司', status: 3, status_name: '面试邀请中', resume: '张三_全栈开发工程师简历.pdf', apply_time: '2026-02-25T10:30:00' },
    { id: 2, student_id: 1, student_name: '张三', student_gender: '男', student_phone: '13800138001', student_email: 'zhangsan@stu.edu.cn', student_college: '计算机科学与技术学院', student_major: '计算机科学与技术', student_grade: '2022级', student_class: '计科2201班', position_id: 6, position_name: '云原生开发工程师（Go/Java）', company_id: 3, company_name: '腾讯云计算（深圳）有限公司', status: 1, status_name: '待处理', resume: '张三_全栈开发工程师简历.pdf', apply_time: '2026-02-26T15:10:00' },
    { id: 3, student_id: 1, student_name: '张三', student_gender: '男', student_phone: '13800138001', student_email: 'zhangsan@stu.edu.cn', student_college: '计算机科学与技术学院', student_major: '计算机科学与技术', student_grade: '2022级', student_class: '计科2201班', position_id: 4, position_name: '数据分析与商业策略工程师', company_id: 2, company_name: '字节跃动信息科技有限公司', status: 2, status_name: '已查看', resume: '张三_全栈开发工程师简历.pdf', apply_time: '2026-02-24T09:20:00' },
    { id: 4, student_id: 2, student_name: '李四', student_gender: '女', student_phone: '13800138002', student_email: 'lisi@stu.edu.cn', student_college: '计算机科学与技术学院', student_major: '软件工程', student_grade: '2022级', student_class: '软件2201班', position_id: 1, position_name: 'Java后端开发工程师（2026校招）', company_id: 1, company_name: '星云智创科技有限公司', status: 5, status_name: '已录用', resume: '李四_Java后端开发简历.pdf', apply_time: '2026-02-18T11:00:00' },
    { id: 5, student_id: 10, student_name: '陈雨桐', student_gender: '女', student_phone: '13800138010', student_email: 'chenyt@stu.edu.cn', student_college: '计算机科学与技术学院', student_major: '软件工程', student_grade: '2022级', student_class: '软件2201班', position_id: 2, position_name: 'Vue3前端开发工程师', company_id: 1, company_name: '星云智创科技有限公司', status: 4, status_name: '面试已接受', resume: '陈雨桐_前端架构设计简历.pdf', apply_time: '2026-02-22T14:00:00' },
    { id: 6, student_id: 5, student_name: '钱七', student_gender: '男', student_phone: '13800138005', student_email: 'qianqi@stu.edu.cn', student_college: '经济管理学院', student_major: '市场营销', student_grade: '2022级', student_class: '营销2201班', position_id: 14, position_name: '人力资源与行政管培生', company_id: 1, company_name: '星云智创科技有限公司', status: 2, status_name: '已查看', resume: '钱七_品牌增长运营简历.pdf', apply_time: '2026-02-23T16:40:00' },
    { id: 7, student_id: 9, student_name: '林晨', student_gender: '男', student_phone: '13800138009', student_email: 'linchen@stu.edu.cn', student_college: '机械与智能制造学院', student_major: '机械设计制造及其自动化', student_grade: '2022级', student_class: '计科2201班', position_id: 3, position_name: '软件开发实习生（可转正）', company_id: 1, company_name: '星云智创科技有限公司', status: 1, status_name: '待处理', resume: '林晨_工业自动化控制简历.pdf', apply_time: '2026-02-27T09:15:00' },
    { id: 8, student_id: 11, student_name: '黄子涵', student_gender: '男', student_phone: '13800138011', student_email: 'huangzh@stu.edu.cn', student_college: '经济管理学院', student_major: '金融学', student_grade: '2022级', student_class: '金融2201班', position_id: 14, position_name: '人力资源与行政管培生', company_id: 1, company_name: '星云智创科技有限公司', status: 6, status_name: '已拒绝', resume: '黄子涵_商业分析实习简历.pdf', apply_time: '2026-02-20T13:30:00' },
    { id: 9, student_id: 3, student_name: '王五', student_gender: '男', student_phone: '13800138003', student_email: 'wangwu@stu.edu.cn', student_college: '计算机科学与技术学院', student_major: '数据科学与大数据技术', student_grade: '2022级', student_class: '数科2201班', position_id: 4, position_name: '数据分析与商业策略工程师', company_id: 2, company_name: '字节跃动信息科技有限公司', status: 5, status_name: '已录用', resume: '王五_数据分析与算法简历.pdf', apply_time: '2026-02-15T10:00:00' },
    { id: 10, student_id: 4, student_name: '赵六', student_gender: '女', student_phone: '13800138004', student_email: 'zhaoliu@stu.edu.cn', student_college: '经济管理学院', student_major: '金融学', student_grade: '2022级', student_class: '金融2201班', position_id: 8, position_name: '金融科技开发专员', company_id: 4, company_name: '东方证券股份有限公司', status: 5, status_name: '已录用', resume: '赵六_证券量化研究简历.pdf', apply_time: '2026-02-12T10:00:00' },
    { id: 11, student_id: 6, student_name: '孙八', student_gender: '女', student_phone: '13800138006', student_email: 'sunba@stu.edu.cn', student_college: '电子信息工程学院', student_major: '通信工程', student_grade: '2022级', student_class: '通信2201班', position_id: 10, position_name: '嵌入式软件开发工程师（C/C++）', company_id: 5, company_name: '蔚来智能制造研究院', status: 5, status_name: '已录用', resume: '孙八_嵌入式系统开发简历.pdf', apply_time: '2026-02-10T10:00:00' }
  ],
  interviews: [
    { id: 1, application_id: 1, student_id: 1, position_id: 1, company_id: 1, interview_time: '2026-03-10T14:30:00', location: '星云智创北京研发中心A座5层 / 腾讯会议室', status: 1, remarks: '技术一面：考察Java集合、JVM调优及数据库索引设计' },
    { id: 2, application_id: 5, student_id: 10, position_id: 2, company_id: 1, interview_time: '2026-03-08T10:00:00', location: '线上视频面试间 #204', status: 1, remarks: '前端二面：Vue3响应式原理与前端工程化' },
    { id: 3, application_id: 4, student_id: 2, position_id: 1, company_id: 1, interview_time: '2026-02-20T15:00:00', location: '星云智创北京研发中心', status: 2, remarks: '终面通过，已发录用通知' }
  ],
  interviewFeedbacks: [
    { id: 1, application_id: 4, feedback_type: 'company', user_id: 1, user_name: '星云智创科技有限公司', content: '基础扎实，并发与MySQL索引分析清晰，沟通积极，推荐录用。', rating: 5, status: 1, create_time: '2026-02-21T16:00:00' },
    { id: 2, application_id: 5, feedback_type: 'student', user_id: 10, user_name: '陈雨桐', content: '面试官非常耐心，围绕实际业务性能优化探讨深入，收获很大。', rating: 5, status: 1, create_time: '2026-03-08T12:00:00' }
  ],
  employmentRecords: [
    { id: 1, student_id: 2, student_name: '李四', company_id: 1, company_name: '星云智创科技有限公司', position_id: 1, position_name: 'Java后端开发工程师（2026校招）', employment_status: 1, sign_date: '2026-01-18T10:00:00', start_date: '2026-07-01T09:00:00', salary: 18000, contract_period: '3年', teacher_id: 1, teacher_name: '李明', remarks: '三方协议已网签备案', create_time: '2026-01-18T10:00:00' },
    { id: 2, student_id: 3, student_name: '王五', company_id: 2, company_name: '字节跃动信息科技有限公司', position_id: 4, position_name: '数据分析与商业策略工程师', employment_status: 1, sign_date: '2026-02-05T10:00:00', start_date: '2026-07-01T09:00:00', salary: 21000, contract_period: '3年', teacher_id: 1, teacher_name: '李明', remarks: '春招提前批录用签约', create_time: '2026-02-05T10:00:00' },
    { id: 3, student_id: 4, student_name: '赵六', company_id: 4, company_name: '东方证券股份有限公司', position_id: 8, position_name: '金融科技开发专员', employment_status: 1, sign_date: '2026-02-19T14:00:00', start_date: '2026-07-01T09:00:00', salary: 16000, contract_period: '3年', teacher_id: 3, teacher_name: '周文博', remarks: '已完成线上签约', create_time: '2026-02-19T14:00:00' },
    { id: 4, student_id: 6, student_name: '孙八', company_id: 5, company_name: '蔚来智能制造研究院', position_id: 10, position_name: '嵌入式软件开发工程师（C/C++）', employment_status: 1, sign_date: '2026-03-04T11:00:00', start_date: '2026-07-05T09:00:00', salary: 19500, contract_period: '3年', teacher_id: 1, teacher_name: '李明', remarks: '已签约并办理实习手续', create_time: '2026-03-04T11:00:00' },
    { id: 5, student_id: 8, student_name: '吴十', company_id: 6, company_name: '启航在线教育科技有限公司', position_id: 11, position_name: '高校技术实训讲师', employment_status: 2, sign_date: '2026-03-15T15:00:00', start_date: '2026-06-20T09:00:00', salary: 11000, contract_period: '2年', teacher_id: 2, teacher_name: '王静', remarks: '校企合作专项录用', create_time: '2026-03-15T15:00:00' },
    { id: 6, student_id: 10, student_name: '陈雨桐', company_id: 1, company_name: '星云智创科技有限公司', position_id: 2, position_name: 'Vue3前端开发工程师', employment_status: 1, sign_date: '2026-04-02T10:00:00', start_date: '2026-07-01T09:00:00', salary: 16500, contract_period: '3年', teacher_id: 2, teacher_name: '王静', remarks: '实习表现优秀直接转正签约', create_time: '2026-04-02T10:00:00' }
  ],
  studentGuidance: [
    { id: 1, student_id: 1, student_name: '张三', teacher_id: 1, teacher_name: '李明', guidance_type: '简历修改', content: '建议将Spring Boot微服务与Redis缓存项目置于简历首位，补充QPS压测量化成果。', follow_up_status: 1, next_follow_time: '2026-03-12T15:00:00', create_time: '2026-02-20T10:00:00' },
    { id: 2, student_id: 5, student_name: '钱七', teacher_id: 1, teacher_name: '李明', guidance_type: '面试技巧', content: '模拟了校园增长方案Case分析，重点强化数据漏斗归因表达逻辑。', follow_up_status: 0, next_follow_time: '2026-03-14T14:00:00', create_time: '2026-02-23T11:30:00' },
    { id: 3, student_id: 9, student_name: '林晨', teacher_id: 1, teacher_name: '李明', guidance_type: '就业指导', content: '梳理机械与工业自动化跨界转嵌入式开发路线，推荐投递新能源汽车制造企业。', follow_up_status: 1, next_follow_time: '2026-03-16T10:00:00', create_time: '2026-02-25T16:20:00' },
    { id: 4, student_id: 2, student_name: '李四', teacher_id: 1, teacher_name: '李明', guidance_type: '职业规划', content: '已签约星云智创，指导确认三方协议细节与入职前云原生技术栈准备计划。', follow_up_status: 2, next_follow_time: '', create_time: '2026-02-18T17:00:00' },
    { id: 5, student_id: 11, student_name: '黄子涵', teacher_id: 1, teacher_name: '李明', guidance_type: '心理咨询', content: '帮助缓解求职焦虑，制定每日定投3家目标企业的节奏化求职计划。', follow_up_status: 0, next_follow_time: '2026-03-18T09:30:00', create_time: '2026-02-26T14:00:00' }
  ],
  guidance: [
    { id: 1, title: '2026届春招技术岗简历黄金结构与STAR法则实战', category: '简历指导', summary: '拆解大厂HR筛简历的前8秒关注点，手把手教你用STAR法则量化技术成果。', content: '<h3>一、一页纸排版原则</h3><p>应届生简历严格控制在一页A4纸内，突出教育背景、核心技术栈、2-3个高含金量项目及实习经历。</p><h3>二、STAR法则写项目</h3><p>按Situation（背景）-Task（目标）-Action（个人贡献）-Result（量化指标）展开，避免只罗列功能清单。</p><h3>三、常见避坑</h3><p>切忌填写无根据的“精通XX”，改用“熟练使用/具备线上排障经验”配合真实项目佐证。</p>', cover_image: '', teacher_id: 1, teacher_name: '李明', author_name: '李明', view_count: 428, status: 1, create_time: '2026-02-10T09:00:00' },
    { id: 2, title: 'Java与前端校招高频技术面考点全景复盘', category: '面试技巧', summary: '覆盖操作系统、计算机网络、MySQL索引、Spring事务及Vue3响应式原理。', content: '<h3>一、基础原理深挖</h3><p>企业一面重点关注基础知识：TCP三次握手与TIME_WAIT状态、InnoDB B+树索引结构及MVCC多版本并发控制。</p><h3>二、手撕代码建议</h3><p>高频考察链表反转、LRU缓存、二叉树层序遍历与滑动窗口，面试时先口述思路与复杂度再编码。</p>', cover_image: '', teacher_id: 1, teacher_name: '李明', author_name: '李明', view_count: 356, status: 1, create_time: '2026-02-14T14:30:00' },
    { id: 3, title: '如何科学规划大四下学期的考研复试与春招双线并行', category: '职业规划', summary: '在关键时间节点合理分配精力，把握金三银四春招补录黄金期。', content: '<h3>一、时间管理策略</h3><p>在准备考研复试的同时，利用周末完善在线简历并投递春季校招专场，两手准备降低不确定性风险。</p><h3>二、企业录用评估维度</h3><p>建议从城市发展、导师团队、业务成熟度及薪资结构综合考量。</p>', cover_image: '', teacher_id: 1, teacher_name: '李明', author_name: '李明', view_count: 289, status: 1, create_time: '2026-02-18T11:00:00' },
    { id: 4, title: '求职压力心理调适：从容面对“已读不回”与拒信', category: '心理调适', summary: '建立健康的求职预期与复盘习惯，拒绝无意义内耗。', content: '<h3>一、把每次面试当作免费教练</h3><p>每次面试后记录卡壳的问题并在当晚补齐笔记，三次复盘后通过率通常会显著提升。</p><h3>二、保持社交与作息节律</h3><p>遇到瓶颈时多与就业指导老师和同学沟通，学校就业中心提供全周期心理支持。</p>', cover_image: '', teacher_id: 2, teacher_name: '王静', author_name: '王静', view_count: 214, status: 1, create_time: '2026-02-20T16:00:00' },
    { id: 5, title: '三方协议签约必读：违约金、档案调转与试用期权益保护', category: '求职技巧', summary: '签订就业协议前必须逐条确认的五项关键条款，保护个人合法权益。', content: '<h3>一、三方协议的核心约束</h3><p>确认企业是否解决户籍或档案托管地址、试用期薪资比例（不得低于转正80%）及合理违约金条款。</p><h3>二、电子网签流程</h3><p>在全国高校毕业生毕业去向登记平台核对无误后再确认签章。</p>', cover_image: '', teacher_id: 3, teacher_name: '周文博', author_name: '周文博', view_count: 392, status: 1, create_time: '2026-02-24T10:15:00' }
  ],
  employmentInfos: [
    { id: 1, title: '2026年数字经济与人工智能行业校园招聘趋势报告', info_type: '行业动态', content: '随着生成式AI与云原生基础设施在各行业加速落地，兼具工程开发能力与大模型应用经验的复合型毕业生需求同比增长34%。云计算、新能源汽车软件、企业级SaaS及工业自动化成为吸纳应届生规模最大的四大细分领域。建议工科同学夯实数据结构与后端系统设计能力，跨学科提升工程化落地经验。', cover_image: '', author_name: '就业指导中心', author_type: 'admin', author_id: 1, view_count: 542, status: 1, create_time: '2026-02-15T09:00:00' },
    { id: 2, title: '拿到多个Offer后如何理性决策：城市、薪资与成长空间权重分析', info_type: '职场经验', content: '选择第一份工作时，建议优先考察三个维度：第一，所属业务线是否处于公司核心增长方向；第二，直属团队的技术氛围与导师培养机制；第三，城市生活成本与个人长期发展规划的匹配度。对于研发类毕业生，技术沉淀速度往往比首年薪资小数目差异更具长期价值。', cover_image: '', author_name: '校友职业导师团', author_type: 'teacher', author_id: 1, view_count: 418, status: 1, create_time: '2026-02-18T14:20:00' },
    { id: 3, title: '国家及地方应届高校毕业生基层就业与见习补贴政策解读', info_type: '政策解读', content: '为进一步促进高校毕业生高质量充分就业，各省市持续加大政策支持力度：包括中小企业吸纳高校毕业生社保补贴、就业见习生活费补贴、青年人才租房安居补贴以及“三支一扶”“西部计划”专项招录渠道，应届毕业生可登录省市人社局官网按批次申领。', cover_image: '', author_name: '招就处政策组', author_type: 'admin', author_id: 1, view_count: 615, status: 1, create_time: '2026-02-20T10:30:00' },
    { id: 4, title: '2026春招新动向：复合型研发与出海业务人才需求攀升', info_type: '就业趋势', content: '今年春季校园招聘呈现两大显著特征：一是新能源汽车供应链和工业软件企业校招名额持续扩张；二是跨境电商、海外云服务及涉外合规类岗位对“外语+专业技能”的复合背景要求提高，商务英语、金融科技与数据分析专业迎来交叉就业机遇。', cover_image: '', author_name: '数据研究组', author_type: 'admin', author_id: 1, view_count: 329, status: 1, create_time: '2026-02-22T11:00:00' },
    { id: 5, title: '高校毕业生自主创业税收减免、担保贷款与孵化园区入驻指南', info_type: '创业指导', content: '持有毕业年度内《就业创业证》的毕业生创办小微企业，可申请最高30万元创业担保贷款并享受财政贴息，以及学校大学生创新创业孵化基地两年免费工位、知识产权申报辅导和投融资路演对接服务。', cover_image: '', author_name: '创新创业学院', author_type: 'teacher', author_id: 2, view_count: 267, status: 1, create_time: '2026-02-25T16:40:00' }
  ],
  announcements: [
    { id: 1, title: '关于开展2026届毕业生春季大型校园双选会暨线上供需对接月的通知', category: '招聘动态', content: '<p>各学院、全体2026届毕业生：</p><p>学校定于2026年3月至4月举办“春风护航”春季大型校园双选会，共邀请120余家用人单位进校选才，涵盖信息技术、智能制造、金融证券及教育科研等行业。</p><p>请同学们提前在系统完善个人简历并关注招聘会模块预约报名，现场参会请携带学生证及纸质简历3-5份。</p>', cover_image: '', author_name: '招生就业处', author_type: 'admin', author_id: 1, is_top: 1, view_count: 892, status: 1, create_time: '2026-02-20T08:30:00' },
    { id: 2, title: '2026届高校毕业生全国网签系统操作流程与档案派遣时间安排', category: '政策法规', content: '<p>全体2026届毕业生注意：</p><p>2026届毕业生毕业去向登记与电子就业协议网签已全面开启。请已在企业落实就业的同学核对用人单位组织机构代码与档案接收地址，避免影响6月集中派遣。</p><p>如有违约重签需求，需经原签约单位出具正式解约函并经学院辅导员审核。</p>', cover_image: '', author_name: '学生事务中心', author_type: 'admin', author_id: 1, is_top: 1, view_count: 745, status: 1, create_time: '2026-02-18T10:00:00' },
    { id: 3, title: '关于开设“一对一简历门诊与模拟面试工作坊”的通知', category: '就业指导', content: '<p>为帮助同学们提升春季求职竞争力，就业指导中心每周三、周五下午14:00-17:00在大学生活动中心205室提供企业HR现场简历精修与结构化模拟面试服务。</p><p>可在教师控制台指导预约或通过留言咨询板块提前登记问题。</p>', cover_image: '', author_name: '就业指导教研室', author_type: 'teacher', author_id: 1, is_top: 0, view_count: 460, status: 1, create_time: '2026-02-15T14:00:00' },
    { id: 4, title: '2026届困难群体毕业生求职创业补贴申领审核结果公示说明', category: '通知公告', content: '<p>按照省教育厅及人社部门统一部署，我校2026届毕业生求职创业补贴初审工作已圆满完成，公示期内如有疑问请联系招生就业处资助科核实。</p>', cover_image: '', author_name: '招生就业处', author_type: 'admin', author_id: 1, is_top: 0, view_count: 518, status: 1, create_time: '2026-02-12T09:15:00' }
  ],
  jobFairs: [
    { id: 1, title: '2026届春季软件与人工智能专场双选会', description: '聚焦软件研发、大数据、云原生、大模型算法方向，星云智创、字节跃动、腾讯云等50+头部科技企业现场直面直招，设立简历诊断专区。', location: '大学生活动中心一楼报告厅（线下双选会）', fair_time: '2026-03-28T09:00:00', end_time: '2026-03-28T16:30:00', organizer: '学校招生就业处 & 计算机学院', contact_phone: '010-82318001', max_participants: 600, current_participants: 342, registered_keys: [], status: 1, create_time: '2026-02-20T10:00:00' },
    { id: 2, title: '智能制造与新能源汽车产业链名企巡回招聘会', description: '蔚来智能制造研究院及长三角多家先进制造研究院联袂来校，面向机械工程、通信工程、嵌入式软件专业学生开展集中笔面试。', location: '工科楼大厅就业广场（线下双选会）', fair_time: '2026-04-06T13:30:00', end_time: '2026-04-06T17:30:00', organizer: '机械与智能制造学院', contact_phone: '010-82318002', max_participants: 400, current_participants: 218, registered_keys: [], status: 1, create_time: '2026-02-22T10:00:00' },
    { id: 3, title: '金融科技、证券与跨境贸易名企空中双选会（线上专场）', description: '东方证券、海风跨境集团等35家重点企业开设线上视频面试直播间，足不出户即可一键投递并连线HR实时答疑。', location: '毕业生就业管理系统空中宣讲平台（线上专场）', fair_time: '2026-04-12T14:00:00', end_time: '2026-04-12T18:00:00', organizer: '经济管理学院 & 外国语学院', contact_phone: '010-82318003', max_participants: 1000, current_participants: 486, registered_keys: [], status: 1, create_time: '2026-02-25T10:00:00' },
    { id: 4, title: '2026届综合类毕业生春季大型校园招聘会暨校企签约节', description: '涵盖互联网、国有重点企业、银行证券及高校科研院所共100余个展位，现场同步提供三方协议盖章与户档政策咨询。', location: '校体育馆主馆', fair_time: '2026-04-20T09:00:00', end_time: '2026-04-20T16:00:00', organizer: '学校招生就业处', contact_phone: '010-82318000', max_participants: 1500, current_participants: 790, registered_keys: [], status: 1, create_time: '2026-02-28T10:00:00' }
  ],
  messages: [
    { id: 1, title: '电子三方协议盖章及违约流程咨询', subject: '电子三方协议盖章及违约流程咨询', type: '政策咨询', name: '张三', authorName: '张三', student_name: '张三', email: 'zhangsan@stu.edu.cn', phone: '13800138001', user_id: 1, user_type: 'student', content: '老师您好，请问如果前期已收到保底实习转正意向并走网签，后续收到更匹配的国企Offer时解约重签需要准备哪些材料？', reply: '你好！解约重签需要原签约企业出具加盖公章的书面《解约同意函》，上传至全国网签平台并交由学院辅导员审核后即可重新申领新协议，全流程约2-3个工作日完成。', reply_by: '李明教师', reply_time: '2026-02-24T11:20:00', is_replied: 1, status: 1, create_time: '2026-02-24T09:15:00' },
    { id: 2, title: 'Java校招技术面试一般重点考察哪些项目深度？', subject: 'Java校招技术面试一般重点考察哪些项目深度？', type: '就业问题', name: '李四', authorName: '李四', student_name: '李四', email: 'lisi@stu.edu.cn', phone: '13800138002', user_id: 2, user_type: 'student', content: '想请教一下导师，做校园管理系统或者电商秒杀项目时，面试官通常会从哪些角度追问设计细节？', reply: '建议重点准备缓存一致性（Redis+MySQL双写）、分布式锁防超卖、慢SQL索引优化以及异常降级策略，最好能结合自己做过的压测数据进行说明。', reply_by: '李明教师', reply_time: '2026-02-25T16:05:00', is_replied: 1, status: 1, create_time: '2026-02-25T14:10:00' },
    { id: 3, title: 'PDF简历上传大小及命名格式说明咨询', subject: 'PDF简历上传大小及命名格式说明咨询', type: '技术问题', name: '张三', authorName: '张三', student_name: '张三', email: 'zhangsan@stu.edu.cn', phone: '13800138001', user_id: 1, user_type: 'student', content: '请问系统目前支持的最大PDF简历体积是多少，命名推荐使用“姓名-岗位-学校”格式吗？', reply: '', reply_by: '', reply_time: '', is_replied: 0, status: 0, create_time: '2026-02-27T10:30:00' },
    { id: 4, title: '机械专业跨行应聘嵌入式软件岗如何弥补课程背景？', subject: '机械专业跨行应聘嵌入式软件岗如何弥补课程背景？', type: '就业问题', name: '林晨', authorName: '林晨', student_name: '林晨', email: 'linchen@stu.edu.cn', phone: '13800138009', user_id: 9, user_type: 'student', content: '我做过STM32机械臂控制竞赛项目，请问投递新能源车企嵌入式岗位时竞争力如何？', reply: '', reply_by: '', reply_time: '', is_replied: 0, status: 0, create_time: '2026-02-27T15:45:00' }
  ],
  posts: [
    { id: 1, title: '星云智创春招一面面经分享（Java后端方向）', content: '一面大约45分钟，围绕Spring Boot自动装配、ConcurrentHashMap源码、MySQL事务隔离级别展开，面试官很友好。', post_type: 'article', user_type: 'student', user_id: 2, user_name: '李四', cover_image: '', view_count: 142, status: 1, create_time: '2026-02-21T20:00:00' },
    { id: 2, title: '计算机学院2026届技术简历互助修改沙龙圆满举行', content: '共有40余位同学带着打印简历与学长姐及辅导员交流，现场修改亮点突出。', post_type: 'activity', user_type: 'company', user_id: 1, user_name: '星云智创科技有限公司', cover_image: '', view_count: 98, status: 1, create_time: '2026-02-23T18:30:00' }
  ],
  logs: [
    { id: 1, username: 'admin', userType: 'admin', operation: '审核企业资质', module: '企业管理', ip: '127.0.0.1', description: '管理员审核通过“星云智创科技有限公司”入驻申请', status: 1, executionTime: 18, create_time: '2026-02-26T09:10:00' },
    { id: 2, username: '2022001', userType: 'student', operation: '投递职位', module: '求职管理', ip: '127.0.0.1', description: '学生“张三”投递了“云原生开发工程师（Go/Java）”', status: 1, executionTime: 24, create_time: '2026-02-26T15:10:00' },
    { id: 3, username: 'techcorp', userType: 'company', operation: '发布新职位', module: '职位管理', ip: '127.0.0.1', description: '企业“星云智创科技有限公司”发布了“人力资源与行政管培生”', status: 1, executionTime: 15, create_time: '2026-02-24T10:00:00' },
    { id: 4, username: 'teacher01', userType: 'teacher', operation: '回复学生留言', module: '咨询回复', ip: '127.0.0.1', description: '教师“李明”回复了“Java校招技术面试”咨询问题', status: 1, executionTime: 12, create_time: '2026-02-25T16:05:00' }
  ]
}

// Separate demo credentials map so passwords are never exposed on returned objects
const DEFAULT_PASSWORDS = {
  student: Object.fromEntries(initialSeed.students.map(s => [s.student_id, '123456'])),
  company: Object.fromEntries(initialSeed.companies.map(c => [c.username, '123456'])),
  teacher: Object.fromEntries(initialSeed.teachers.map(t => [t.username, 'teacher123'])),
  admin: { admin: 'admin123' }
}

const clone = (val) => JSON.parse(JSON.stringify(val))

const loadDb = () => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (raw) {
      const parsed = JSON.parse(raw)
      // Ensure every collection key exists if older schema was cached
      return {
        ...clone(initialSeed),
        ...parsed,
        passwords: {
          student: { ...DEFAULT_PASSWORDS.student, ...(parsed.passwords?.student || {}) },
          company: { ...DEFAULT_PASSWORDS.company, ...(parsed.passwords?.company || {}) },
          teacher: { ...DEFAULT_PASSWORDS.teacher, ...(parsed.passwords?.teacher || {}) },
          admin: { ...DEFAULT_PASSWORDS.admin, ...(parsed.passwords?.admin || {}) }
        }
      }
    }
  } catch (e) {
    console.warn('读取本地Mock存储失败，使用默认演示数据:', e)
  }
  return {
    ...clone(initialSeed),
    passwords: clone(DEFAULT_PASSWORDS)
  }
}

const saveDb = (db) => {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(db))
  } catch (e) {
    console.warn('持久化本地Mock存储失败:', e)
  }
}

export const resetMockDatabase = () => {
  localStorage.removeItem(STORAGE_KEY)
  return loadDb()
}

export const getDb = () => loadDb()
export const updateDb = (mutator) => {
  const db = loadDb()
  const result = mutator(db)
  saveDb(db)
  return result
}

export const nextId = (list) => {
  if (!Array.isArray(list) || list.length === 0) return 1
  return Math.max(...list.map(item => Number(item.id) || 0)) + 1
}

export const STATUS_NAMES = {
  1: '待处理',
  2: '已查看',
  3: '面试邀请中',
  4: '面试已接受',
  5: '已录用',
  6: '已拒绝'
}

export const computeMockStatistics = (db = loadDb()) => {
  const students = db.students || []
  const companies = db.companies || []
  const positions = db.positions || []
  const applications = db.applications || []
  const records = db.employmentRecords || []
  const colleges = db.colleges || []

  const employedStudentIds = new Set([
    ...records.filter(r => r.employment_status !== 3).map(r => r.student_id),
    ...students.filter(s => s.status === 2).map(s => s.id)
  ])

  const totalStudents = students.length
  const employedCount = employedStudentIds.size
  const unemployedCount = Math.max(0, totalStudents - employedCount)
  const rate = totalStudents > 0 ? ((employedCount / totalStudents) * 100).toFixed(2) : '0.00'

  const collegeEmployment = colleges.map(c => {
    const colStudents = students.filter(s => s.college === c.name || s.college_id === c.id)
    const emp = colStudents.filter(s => employedStudentIds.has(s.id)).length
    const tot = colStudents.length
    return {
      name: c.name,
      total: tot,
      employed: emp,
      rate: tot > 0 ? ((emp / tot) * 100).toFixed(2) : '0.00'
    }
  })

  const majorGroups = new Map()
  students.forEach(s => {
    const key = s.major || '未分配专业'
    if (!majorGroups.has(key)) majorGroups.set(key, [])
    majorGroups.get(key).push(s)
  })
  const majorEmployment = Array.from(majorGroups.entries())
    .map(([name, list]) => {
      const emp = list.filter(s => employedStudentIds.has(s.id)).length
      const tot = list.length
      return {
        name,
        total: tot,
        employed: emp,
        rate: tot > 0 ? ((emp / tot) * 100).toFixed(2) : '0.00'
      }
    })
    .sort((a, b) => parseFloat(b.rate) - parseFloat(a.rate))

  const posTypeCounts = new Map()
  positions.forEach(p => {
    const type = p.job_type || '其他'
    posTypeCounts.set(type, (posTypeCounts.get(type) || 0) + 1)
  })
  const positionDistribution = Array.from(posTypeCounts.entries()).map(([name, value]) => ({ name, value }))

  const salaryBuckets = new Map([
    ['5k以下', 0],
    ['5k-10k', 0],
    ['10k-15k', 0],
    ['15k-20k', 0],
    ['20k以上', 0]
  ])
  positions.forEach(p => {
    const avg = ((Number(p.salary_min) || 0) + (Number(p.salary_max) || 0)) / 2
    if (avg < 5000) salaryBuckets.set('5k以下', salaryBuckets.get('5k以下') + 1)
    else if (avg < 10000) salaryBuckets.set('5k-10k', salaryBuckets.get('5k-10k') + 1)
    else if (avg < 15000) salaryBuckets.set('10k-15k', salaryBuckets.get('10k-15k') + 1)
    else if (avg < 20000) salaryBuckets.set('15k-20k', salaryBuckets.get('15k-20k') + 1)
    else salaryBuckets.set('20k以上', salaryBuckets.get('20k以上') + 1)
  })
  const salaryDistribution = Array.from(salaryBuckets.entries()).map(([name, value]) => ({ name, value }))

  const months = Array.from({ length: 12 }, (_, i) => `${i + 1}月`)
  const monthCounts = new Map(months.map(m => [m, 0]))
  records.forEach(r => {
    if (r.sign_date) {
      const dt = new Date(r.sign_date)
      if (!Number.isNaN(dt.getTime())) {
        const key = `${dt.getMonth() + 1}月`
        monthCounts.set(key, (monthCounts.get(key) || 0) + 1)
      }
    }
  })
  const monthlyTrend = Array.from(monthCounts.entries()).map(([month, count]) => ({ month, count }))

  return {
    overview: {
      studentCount: totalStudents,
      companyCount: companies.length,
      positionCount: positions.length,
      applicationCount: applications.length,
      employedCount,
      pendingApplications: applications.filter(a => a.status === 1).length,
      acceptedApplications: applications.filter(a => a.status === 5).length
    },
    employmentRate: {
      total: totalStudents,
      employed: employedCount,
      unemployed: unemployedCount,
      rate,
      employmentRate: rate
    },
    collegeEmployment,
    majorEmployment,
    positionDistribution,
    salaryDistribution,
    monthlyTrend,
    adminDashboardStats: {
      students: totalStudents,
      companies: companies.length,
      teachers: (db.teachers || []).length,
      jobs: positions.length
    }
  }
}

export const computeTeacherReports = (db = loadDb()) => {
  const students = db.students || []
  const total = students.length
  const employed = students.filter(s => s.status === 2).length
  const seeking = students.filter(s => s.status === 1).length
  const graduate = students.filter(s => s.status === 3).length
  const other = students.filter(s => s.status === 4).length
  return {
    totalStudents: total,
    employed,
    seeking,
    graduate,
    other,
    rate: total > 0 ? Math.round((employed / total) * 100) : 0
  }
}

// Re-export convenience named snapshots for backwards compatibility with any direct imports
export const mockColleges = initialSeed.colleges
export const mockMajors = initialSeed.majors
export const mockClasses = initialSeed.classes
export const mockCompanies = initialSeed.companies
export const mockPositions = initialSeed.positions
export const mockGuidance = initialSeed.guidance
export const mockAnnouncements = initialSeed.announcements
export const mockStudents = initialSeed.students
export const mockTeachers = initialSeed.teachers
export const mockEmploymentInfos = initialSeed.employmentInfos
export const mockJobFairs = initialSeed.jobFairs
export const mockMessages = initialSeed.messages
export const mockStatistics = computeMockStatistics(initialSeed).adminDashboardStats
