package com.employment.config;

import com.employment.constants.ApplicationStatus;
import com.employment.entity.*;
import com.employment.repository.*;
import com.employment.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Populates a complete, relationally consistent demo dataset on empty databases
 * (e.g., H2 quickstart mode or fresh MySQL/PostgreSQL deployments).
 */
@Component
@Order(2)
public class DataInitializer implements CommandLineRunner {

    @Autowired private CollegeRepository collegeRepository;
    @Autowired private MajorRepository majorRepository;
    @Autowired private ClazzRepository clazzRepository;
    @Autowired private AdminRepository adminRepository;
    @Autowired private TeacherRepository teacherRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private InterviewRepository interviewRepository;
    @Autowired private InterviewFeedbackRepository interviewFeedbackRepository;
    @Autowired private EmploymentRecordRepository employmentRecordRepository;
    @Autowired private StudentGuidanceRepository studentGuidanceRepository;
    @Autowired private GuidanceRepository guidanceRepository;
    @Autowired private EmploymentInfoRepository employmentInfoRepository;
    @Autowired private AnnouncementRepository announcementRepository;
    @Autowired private JobFairRepository jobFairRepository;
    @Autowired private MessageRepository messageRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private SystemLogRepository systemLogRepository;
    @Autowired private PasswordUtil passwordUtil;

    @Override
    @Transactional
    public void run(String... args) {
        if (collegeRepository.count() > 0 && studentRepository.count() > 0) {
            return;
        }

        // 1. Colleges
        College cs = collegeRepository.save(makeCollege("计算机科学与技术学院", "CS", "培养软件工程、人工智能、大数据等领域技术人才", "陈明哲", "010-82317001"));
        College em = collegeRepository.save(makeCollege("经济管理学院", "EM", "培养金融科技、市场营销与企业管理人才", "林致远", "010-82317002"));
        College ee = collegeRepository.save(makeCollege("电子信息工程学院", "EE", "专注通信工程与嵌入式智能硬件研发", "周海涛", "010-82317003"));
        College fl = collegeRepository.save(makeCollege("外国语学院", "FL", "培养跨文化沟通与涉外商务人才", "苏雅雯", "010-82317004"));
        College me = collegeRepository.save(makeCollege("机械与智能制造学院", "ME", "聚焦工业机器人与智能制造", "韩志强", "010-82317005"));

        // 2. Majors
        Major mCs = majorRepository.save(makeMajor(cs.getId(), "计算机科学与技术", "080901"));
        Major mSe = majorRepository.save(makeMajor(cs.getId(), "软件工程", "080902"));
        Major mDs = majorRepository.save(makeMajor(cs.getId(), "数据科学与大数据技术", "080910T"));
        Major mAi = majorRepository.save(makeMajor(cs.getId(), "人工智能", "080717T"));
        Major mFin = majorRepository.save(makeMajor(em.getId(), "金融学", "020301K"));
        Major mMkt = majorRepository.save(makeMajor(em.getId(), "市场营销", "120202"));
        Major mCe = majorRepository.save(makeMajor(ee.getId(), "通信工程", "080703"));
        Major mEng = majorRepository.save(makeMajor(fl.getId(), "商务英语", "050262"));
        Major mMe = majorRepository.save(makeMajor(me.getId(), "机械设计制造及其自动化", "080202"));

        // 3. Classes
        Clazz cCs1 = clazzRepository.save(makeClazz(mCs.getId(), "计科2201班", "CS2201", "2024届", "李明", 34));
        Clazz cCs2 = clazzRepository.save(makeClazz(mCs.getId(), "计科2202班", "CS2202", "2024届", "李明", 32));
        Clazz cSe1 = clazzRepository.save(makeClazz(mSe.getId(), "软件2201班", "SE2201", "2024届", "王静", 36));
        Clazz cDs1 = clazzRepository.save(makeClazz(mDs.getId(), "数科2201班", "DS2201", "2024届", "李明", 30));
        Clazz cFin1 = clazzRepository.save(makeClazz(mFin.getId(), "金融2201班", "FIN2201", "2024届", "周文博", 38));
        Clazz cMkt1 = clazzRepository.save(makeClazz(mMkt.getId(), "营销2201班", "MKT2201", "2024届", "周文博", 35));
        Clazz cCe1 = clazzRepository.save(makeClazz(mCe.getId(), "通信2201班", "CE2201", "2024届", "李明", 33));
        Clazz cEng1 = clazzRepository.save(makeClazz(mEng.getId(), "商英2201班", "BE2201", "2024届", "王静", 28));

        // 4. Admins & Teachers
        if (!adminRepository.existsByUsername("admin")) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword(passwordUtil.encode("admin123"));
            admin.setName("系统管理员");
            admin.setPhone("13800138000");
            admin.setEmail("admin@university.edu.cn");
            adminRepository.save(admin);
        }

        Teacher t1 = teacherRepository.findByUsername("teacher1").orElseGet(() -> teacherRepository.save(
                makeTeacher("teacher1", "teacher123", "李明", "学生就业指导中心", cs, mCs, "13900139001", "liming@university.edu.cn", cCs1.getId() + "," + cCs2.getId())));
        Teacher t2 = teacherRepository.findByUsername("teacher2").orElseGet(() -> teacherRepository.save(
                makeTeacher("teacher2", "teacher123", "王静", "计算机科学与技术学院", cs, mSe, "13900139002", "wangjing@university.edu.cn", String.valueOf(cSe1.getId()))));
        Teacher t3 = teacherRepository.findByUsername("teacher3").orElseGet(() -> teacherRepository.save(
                makeTeacher("teacher3", "teacher123", "周文博", "经济管理学院", em, mFin, "13900139003", "zhouwb@university.edu.cn", String.valueOf(cFin1.getId()))));

        // 5. Students (matching Login.vue demo account 2024001 / 123456)
        Student s1 = saveStudentIfAbsent("2024001", "张三", "男", "13800138001", "zhangsan@stu.edu.cn", cs, mCs, cCs1, "张三_全栈开发工程师简历.pdf", 1);
        Student s2 = saveStudentIfAbsent("2024002", "李四", "女", "13800138002", "lisi@stu.edu.cn", cs, mSe, cSe1, "李四_Java后端开发简历.pdf", 2);
        Student s3 = saveStudentIfAbsent("2024003", "王五", "男", "13800138003", "wangwu@stu.edu.cn", cs, mDs, cDs1, "王五_数据分析与算法简历.pdf", 2);
        Student s4 = saveStudentIfAbsent("2024004", "赵六", "女", "13800138004", "zhaoliu@stu.edu.cn", em, mFin, cFin1, "赵六_证券量化研究简历.pdf", 2);
        Student s5 = saveStudentIfAbsent("2024005", "钱七", "男", "13800138005", "qianqi@stu.edu.cn", em, mMkt, cMkt1, "钱七_品牌增长运营简历.pdf", 1);
        Student s6 = saveStudentIfAbsent("2024006", "孙八", "女", "13800138006", "sunba@stu.edu.cn", ee, mCe, cCe1, "孙八_嵌入式系统开发简历.pdf", 2);
        Student s7 = saveStudentIfAbsent("2024007", "周九", "男", "13800138007", "zhoujiu@stu.edu.cn", cs, mAi, cCs2, "周九_大模型应用开发简历.pdf", 3);
        Student s8 = saveStudentIfAbsent("2024008", "吴十", "女", "13800138008", "wushi@stu.edu.cn", fl, mEng, cEng1, "吴十_跨境电商运营简历.pdf", 2);
        Student s9 = saveStudentIfAbsent("2024009", "林晨", "男", "13800138009", "linchen@stu.edu.cn", me, mMe, cCs1, "林晨_工业自动化控制简历.pdf", 1);
        Student s10 = saveStudentIfAbsent("2024010", "陈雨桐", "女", "13800138010", "chenyt@stu.edu.cn", cs, mSe, cSe1, "陈雨桐_前端架构设计简历.pdf", 2);
        Student s11 = saveStudentIfAbsent("2024011", "黄子涵", "男", "13800138011", "huangzh@stu.edu.cn", em, mFin, cFin1, "黄子涵_商业分析实习简历.pdf", 1);
        Student s12 = saveStudentIfAbsent("2024012", "徐佳怡", "女", "13800138012", "xujy@stu.edu.cn", fl, mEng, cEng1, "徐佳怡_涉外人力专员简历.pdf", 4);

        // 6. Companies (matching Login.vue demo account alibaba / 123456 + 2 pending audit)
        Company comp1 = saveCompanyIfAbsent("alibaba", "星云智创科技有限公司", "王经理", "13911110001", "hr@xingyun.com", "北京市海淀区中关村软件园8号楼", "专注云原生与企业级AI中间件研发", 1, "营业执照核验通过");
        Company comp2 = saveCompanyIfAbsent("bytedance", "字节跃动信息科技有限公司", "张经理", "13911110002", "campus@bytedance-demo.com", "北京市海淀区知春路甲48号", "面向应届生开放研发、算法及运营岗位", 1, "通过审核");
        Company comp3 = saveCompanyIfAbsent("tencent", "腾讯云计算（深圳）有限公司", "李总监", "13911110003", "campus@tencent-demo.com", "深圳市南山区科技园腾飞大厦", "聚焦云计算与容器底座服务", 1, "通过审核");
        Company comp4 = saveCompanyIfAbsent("dfzq", "东方证券股份有限公司", "刘主管", "13911110004", "hr@dfzq-demo.com", "上海市黄浦区中山南路119号", "提供金融科技研发与投研管培岗位", 1, "通过审核");
        Company comp5 = saveCompanyIfAbsent("nio", "蔚来智能制造研究院", "赵工程师", "13911110005", "talent@nio-demo.com", "上海市嘉定区安亭镇博园路", "智能电动汽车嵌入式及智造软件研发", 1, "通过审核");
        Company comp6 = saveCompanyIfAbsent("qihang_edu", "启航在线教育科技有限公司", "陈老师", "13911110006", "hr@qihang-demo.com", "杭州市滨江区江南大道3850号", "专注高校编程实训数字教育", 1, "通过审核");
        saveCompanyIfAbsent("meddata", "数脉医疗数据有限公司", "孙经理", "13911110007", "hr@shumai-demo.com", "成都市高新区天府软件园E区", "医学影像与临床数据分析服务商", 0, "");
        saveCompanyIfAbsent("seabreeze", "海风跨境贸易集团有限公司", "周总监", "13911110008", "recruit@seabreeze-demo.com", "广州市天河区珠江新城保利中心", "跨境电商供应链与海外运营企业", 0, "");

        // 7. Positions
        Position p1 = positionRepository.save(makePosition(comp1.getId(), "Java后端开发工程师（2026校招）", "全职", 14000, 22000, "北京", 12, "熟悉Java、Spring Boot 3、MySQL与Redis。", "参与云原生微服务平台设计与研发。"));
        Position p2 = positionRepository.save(makePosition(comp1.getId(), "Vue3前端开发工程师", "全职", 12000, 19000, "北京", 8, "精通Vue 3、Vite及ECharts数据可视化。", "负责校园管理平台与数据大屏研发。"));
        Position p3 = positionRepository.save(makePosition(comp1.getId(), "软件开发实习生（可转正）", "实习", 3500, 4800, "北京", 15, "每周出勤不少于4天，具备基础编程能力。", "参与核心业务迭代并享转正评估。"));
        Position p4 = positionRepository.save(makePosition(comp2.getId(), "数据分析与商业策略工程师", "全职", 16000, 25000, "北京", 6, "精通SQL、Python与A/B实验分析。", "负责指标体系搭建与业务转化归因。"));
        Position p5 = positionRepository.save(makePosition(comp2.getId(), "AI应用算法研发工程师", "全职", 22000, 35000, "北京", 5, "熟悉PyTorch、RAG及搜索排序策略。", "研发人岗匹配大模型核心引擎。"));
        Position p6 = positionRepository.save(makePosition(comp3.getId(), "云原生开发工程师（Go/Java）", "全职", 18000, 28000, "深圳", 10, "熟悉网络协议、操作系统与Kubernetes。", "参与容器集群管控面高可用建设。"));
        Position p7 = positionRepository.save(makePosition(comp3.getId(), "安全测试实习生", "实习", 4000, 6000, "深圳", 6, "了解Web常见漏洞与自动化测试脚本。", "协助云产品安全基线核验。"));
        Position p8 = positionRepository.save(makePosition(comp4.getId(), "金融科技开发专员", "全职", 13000, 19000, "上海", 8, "计算机或金融工程背景，熟悉Java/SQL。", "参与财富管理与量化数据平台建设。"));
        Position p9 = positionRepository.save(makePosition(comp4.getId(), "投行与风险控制管培生", "金融类", 10000, 16000, "上海", 6, "金融学、经济类专业，文字及分析功底扎实。", "跨部门轮岗培养金融业务骨干。"));
        Position p10 = positionRepository.save(makePosition(comp5.getId(), "嵌入式软件开发工程师（C/C++）", "技术类", 15000, 24000, "上海", 10, "熟悉C/C++、RTOS及Linux驱动。", "负责车联网控制网关软件研发。"));
        Position p11 = positionRepository.save(makePosition(comp6.getId(), "高校技术实训讲师", "教育类", 8000, 13000, "杭州", 5, "表达清晰，熟悉Java Web或前端全栈。", "承担实训课程讲授与模拟面试指导。"));
        positionRepository.save(makePosition(comp6.getId(), "校园推广兼职大使", "兼职", 2500, 4500, "杭州", 20, "沟通能力强，校内社团骨干优先。", "负责校园宣讲物料与活动执行。"));
        positionRepository.save(makePosition(comp2.getId(), "品牌增长与市场运营专员", "市场类", 9000, 14000, "北京", 7, "市场营销或传播专业优先。", "统筹校园品牌运营与新媒体矩阵。"));
        Position p14 = positionRepository.save(makePosition(comp1.getId(), "人力资源与行政管培生", "行政类", 6500, 9500, "北京", 4, "沟通协调细致，熟练办公协同工具。", "负责校招面试安排与员工关系。"));

        // 8. Applications & Interviews & Feedback
        Application a1 = applicationRepository.save(makeApp(s1.getId(), p1.getId(), comp1.getId(), ApplicationStatus.INTERVIEW_INVITED, s1.getResume()));
        applicationRepository.save(makeApp(s1.getId(), p6.getId(), comp3.getId(), ApplicationStatus.PENDING, s1.getResume()));
        applicationRepository.save(makeApp(s1.getId(), p4.getId(), comp2.getId(), ApplicationStatus.VIEWED, s1.getResume()));
        Application a4 = applicationRepository.save(makeApp(s2.getId(), p1.getId(), comp1.getId(), ApplicationStatus.HIRED, s2.getResume()));
        Application a5 = applicationRepository.save(makeApp(s10.getId(), p2.getId(), comp1.getId(), ApplicationStatus.INTERVIEW_ACCEPTED, s10.getResume()));
        applicationRepository.save(makeApp(s5.getId(), p14.getId(), comp1.getId(), ApplicationStatus.VIEWED, s5.getResume()));
        applicationRepository.save(makeApp(s9.getId(), p3.getId(), comp1.getId(), ApplicationStatus.PENDING, s9.getResume()));
        applicationRepository.save(makeApp(s11.getId(), p14.getId(), comp1.getId(), ApplicationStatus.REJECTED, s11.getResume()));

        interviewRepository.save(makeInterview(a1.getId(), s1.getId(), p1.getId(), comp1.getId(), LocalDateTime.now().plusDays(3), "星云智创研发中心 / 腾讯会议", 1, "技术一面"));
        interviewRepository.save(makeInterview(a5.getId(), s10.getId(), p2.getId(), comp1.getId(), LocalDateTime.now().plusDays(1), "线上视频面试间 #204", 1, "前端二面"));
        interviewRepository.save(makeInterview(a4.getId(), s2.getId(), p1.getId(), comp1.getId(), LocalDateTime.now().minusDays(5), "星云智创北京研发中心", 2, "终面通过"));

        interviewFeedbackRepository.save(makeFeedback(a4.getId(), "company", comp1.getId(), comp1.getCompanyName(), "技术功底扎实，并发与MySQL索引分析清晰。", 5));
        interviewFeedbackRepository.save(makeFeedback(a5.getId(), "student", s10.getId(), s10.getName(), "面试官耐心细致，技术交流收获颇丰。", 5));

        // 9. Employment Records (using Student primary key ID)
        employmentRecordRepository.save(makeEmpRecord(s2, comp1, p1, BigDecimal.valueOf(18000), LocalDateTime.of(2026, 1, 18, 10, 0), t1, "三方协议已网签备案"));
        employmentRecordRepository.save(makeEmpRecord(s3, comp2, p4, BigDecimal.valueOf(21000), LocalDateTime.of(2026, 2, 5, 10, 0), t1, "春招提前批录用签约"));
        employmentRecordRepository.save(makeEmpRecord(s4, comp4, p8, BigDecimal.valueOf(16000), LocalDateTime.of(2026, 2, 19, 14, 0), t3, "已完成线上签约"));
        employmentRecordRepository.save(makeEmpRecord(s6, comp5, p10, BigDecimal.valueOf(19500), LocalDateTime.of(2026, 3, 4, 11, 0), t1, "已签约并办理实习手续"));
        employmentRecordRepository.save(makeEmpRecord(s8, comp6, p11, BigDecimal.valueOf(11000), LocalDateTime.of(2026, 3, 15, 15, 0), t2, "校企合作专项录用"));
        employmentRecordRepository.save(makeEmpRecord(s10, comp1, p2, BigDecimal.valueOf(16500), LocalDateTime.of(2026, 4, 2, 10, 0), t2, "实习转正签约"));

        // 10. Student Guidance Notes
        studentGuidanceRepository.save(makeNote(s1, t1, "简历修改", "建议补充微服务压测数据与缓存架构图说明。", 1));
        studentGuidanceRepository.save(makeNote(s5, t1, "面试技巧", "已完成一次结构化模拟面试，强化数据表达逻辑。", 0));
        studentGuidanceRepository.save(makeNote(s9, t1, "就业指导", "梳理自动化与嵌入式联合方向，推荐新能源企业。", 1));
        studentGuidanceRepository.save(makeNote(s2, t1, "职业规划", "已签约录用，指导核对档案派遣信息。", 2));

        // 11. Public Articles, Info, Announcements, Job Fairs, Messages, Posts, Logs
        guidanceRepository.save(makeGuidance("2026届春招技术岗简历黄金结构与STAR法则实战", "简历指导", "<p>应届生简历突出核心技术栈与2-3个可量化成果项目，使用STAR法则展开项目贡献。</p>", t1, 428));
        guidanceRepository.save(makeGuidance("Java与前端校招高频技术面考点全景复盘", "面试技巧", "<p>系统梳理操作系统、计算机网络、MySQL事务MVCC与Vue3响应式源码高频考题。</p>", t1, 356));
        guidanceRepository.save(makeGuidance("如何平衡考研复试与春季校园招聘双线推进", "职业规划", "<p>科学规划复习与春招专场时间表，做到备考求职两不误。</p>", t1, 289));
        guidanceRepository.save(makeGuidance("求职压力心理调适与面试复盘方法论", "心理调适", "<p>每次面试后梳理问题清单并针对性补齐短板，建立稳定的求职节奏。</p>", t2, 214));

        employmentInfoRepository.save(makeInfo("2026年数字经济与人工智能行业校园招聘趋势报告", "行业动态", "云计算、新能源汽车软件及AI应用研发成为2026届高校毕业生需求增长最快赛道，具备全栈与工程实践能力的应届生极具竞争力。", "就业指导中心", 542));
        employmentInfoRepository.save(makeInfo("收到多份Offer如何做理性决策：行业、团队与城市权重分析", "职场经验", "建议结合直属团队技术沉淀、核心业务成长性与个人长远发展路径综合权衡。", "校友导师团", 418));
        employmentInfoRepository.save(makeInfo("应届高校毕业生见习补贴、落户安居与基层专项政策解读", "政策解读", "各地人社部门面向高校毕业生提供就业见习补贴、小微企业社保补贴与人才安居保障。", "招就处政策组", 615));
        employmentInfoRepository.save(makeInfo("2026春招新动向：复合型研发与出海业务人才需求攀升", "就业趋势", "跨境供应链运营、工业控制软件等交叉专业人才今年春季校招岗位数同比增长显著。", "数据研究组", 329));
        employmentInfoRepository.save(makeInfo("高校毕业生自主创业担保贷款与大学创业园孵化申请指南", "创业指导", "持有《就业创业证》的毕业生创办小微企业可申请贴息担保贷款及两年免费孵化空间。", "创新创业学院", 267));

        announcementRepository.save(makeAnnouncement("关于开展2026届毕业生春季大型校园双选会暨线上供需对接月的通知", "招聘动态", "<p>学校定于2026年3月至4月举办春季大型校园双选会，请同学们提前完善简历并预约参会。</p>", 1, 892));
        announcementRepository.save(makeAnnouncement("2026届高校毕业生全国网签系统操作流程与档案派遣说明", "政策法规", "<p>请已落实去向的毕业生认真核对网签协议与档案转递地址。</p>", 1, 745));
        announcementRepository.save(makeAnnouncement("关于每周三、周五开设“一对一简历门诊”的通知", "就业指导", "<p>大学生活动中心205室提供资深导师及企业HR面对面简历优化服务。</p>", 0, 460));

        jobFairRepository.save(makeJobFair("2026届春季软件与人工智能专场双选会", "50+头部科技企业现场直招，设有一对一简历门诊专区。", "大学生活动中心一楼报告厅（线下双选会）", LocalDateTime.now().plusDays(12), LocalDateTime.now().plusDays(12).plusHours(7), "学校招生就业处 & 计算机学院", "010-82318001", 600, 342));
        jobFairRepository.save(makeJobFair("智能制造与新能源汽车产业链名企招聘会", "蔚来智能制造研究院等产业链重点单位专场笔面试。", "工科楼大厅就业广场（线下双选会）", LocalDateTime.now().plusDays(20), LocalDateTime.now().plusDays(20).plusHours(4), "机械与智能制造学院", "010-82318002", 400, 218));
        jobFairRepository.save(makeJobFair("金融科技与跨境贸易名企空中双选会（线上专场）", "35家重点企业开设线上视频面试直播间。", "毕业生就业管理系统空中宣讲平台（线上专场）", LocalDateTime.now().plusDays(28), LocalDateTime.now().plusDays(28).plusHours(4), "经济管理学院 & 外国语学院", "010-82318003", 1000, 486));

        messageRepository.save(makeMessage("张三", "zhangsan@stu.edu.cn", "13800138001", "电子三方协议盖章及违约流程咨询", "政策咨询", "老师您好，请问网签后如改签其他单位需准备哪些解约材料？", "student", s1.getId(), "需原单位出具书面解约同意函并在系统提交学院审核即可重签，2-3个工作日完成。", "李明教师", 1));
        messageRepository.save(makeMessage("李四", "lisi@stu.edu.cn", "13800138002", "Java校招面试常问哪些高并发细节？", "就业问题", "在做毕业设计时如何体现并发优化和索引设计亮点？", "student", s2.getId(), "重点准备Redis缓存一致性、数据库索引覆盖与慢SQL分析。", "李明教师", 1));
        messageRepository.save(makeMessage("张三", "zhangsan@stu.edu.cn", "13800138001", "PDF简历上传体积限制与格式建议", "技术问题", "请问目前系统支持的最大PDF大小以及命名规范要求？", "student", s1.getId(), null, null, 0));

        postRepository.save(makePost("星云智创春招技术面面经分享", "一面围绕Spring Boot、Redis和JVM调优展开，整体沟通氛围很好。", "article", "student", s2.getId(), s2.getName()));
        postRepository.save(makePost("计算机学院简历互助沙龙活动回顾", "40余名毕业生参与线下简历精修。", "activity", "company", comp1.getId(), comp1.getCompanyName()));

        systemLogRepository.save(makeLog("admin", "admin", "审核企业资质", "企业管理", "管理员审核通过星云智创科技有限公司入驻申请"));
        systemLogRepository.save(makeLog("2024001", "student", "投递职位", "求职管理", "学生张三投递了云原生开发工程师岗位"));
        systemLogRepository.save(makeLog("alibaba", "company", "发布职位", "职位管理", "企业发布了Java后端开发工程师（2026校招）"));
        systemLogRepository.save(makeLog("teacher1", "teacher", "回复留言", "咨询管理", "教师李明回复了学生就业咨询留言"));
    }

    private College makeCollege(String name, String code, String desc, String dean, String phone) {
        College c = new College();
        c.setName(name);
        c.setCode(code);
        c.setDescription(desc);
        c.setDean(dean);
        c.setPhone(phone);
        return c;
    }

    private Major makeMajor(Integer collegeId, String name, String code) {
        Major m = new Major();
        m.setCollegeId(collegeId);
        m.setName(name);
        m.setCode(code);
        m.setDegree("学士");
        m.setDuration(4);
        return m;
    }

    private Clazz makeClazz(Integer majorId, String name, String code, String grade, String headTeacher, int count) {
        Clazz c = new Clazz();
        c.setMajorId(majorId);
        c.setName(name);
        c.setCode(code);
        c.setGrade(grade);
        c.setHeadTeacher(headTeacher);
        c.setStudentCount(count);
        return c;
    }

    private Teacher makeTeacher(String username, String rawPwd, String name, String dept, College college, Major major, String phone, String email, String classIds) {
        Teacher t = new Teacher();
        t.setUsername(username);
        t.setPassword(passwordUtil.encode(rawPwd));
        t.setName(name);
        t.setDepartment(dept);
        t.setCollegeId(college.getId());
        t.setCollegeName(college.getName());
        t.setMajorId(major.getId());
        t.setMajorName(major.getName());
        t.setPhone(phone);
        t.setEmail(email);
        t.setClassIds(classIds);
        return t;
    }

    private Student saveStudentIfAbsent(String stuId, String name, String gender, String phone, String email,
                                        College college, Major major, Clazz clazz, String resume, int status) {
        return studentRepository.findByStudentId(stuId).orElseGet(() -> {
            Student s = new Student();
            s.setStudentId(stuId);
            s.setName(name);
            s.setPassword(passwordUtil.encode("123456"));
            s.setGender(gender);
            s.setPhone(phone);
            s.setEmail(email);
            s.setCollege(college.getName());
            s.setCollegeId(college.getId());
            s.setMajor(major.getName());
            s.setMajorId(major.getId());
            s.setGrade("2024届");
            s.setClassName(clazz.getName());
            s.setClassId(clazz.getId());
            s.setResume(resume);
            s.setStatus(status);
            return studentRepository.save(s);
        });
    }

    private Company saveCompanyIfAbsent(String username, String companyName, String contact, String phone, String email,
                                        String address, String desc, int auditStatus, String remark) {
        return companyRepository.findByUsername(username).orElseGet(() -> {
            Company c = new Company();
            c.setUsername(username);
            c.setPassword(passwordUtil.encode("123456"));
            c.setCompanyName(companyName);
            c.setContactPerson(contact);
            c.setPhone(phone);
            c.setEmail(email);
            c.setAddress(address);
            c.setDescription(desc);
            c.setAuditStatus(auditStatus);
            c.setAuditRemark(remark);
            c.setStatus(1);
            return companyRepository.save(c);
        });
    }

    private Position makePosition(Integer companyId, String name, String type, int minSal, int maxSal,
                                  String location, int recruitNum, String req, String desc) {
        Position p = new Position();
        p.setCompanyId(companyId);
        p.setPositionName(name);
        p.setJobType(type);
        p.setSalaryMin(BigDecimal.valueOf(minSal));
        p.setSalaryMax(BigDecimal.valueOf(maxSal));
        p.setLocation(location);
        p.setRecruitNum(recruitNum);
        p.setRequirements(req);
        p.setDescription(desc);
        p.setStatus(1);
        return p;
    }

    private Application makeApp(Integer stuId, Integer posId, Integer compId, Integer status, String resume) {
        Application a = new Application();
        a.setStudentId(stuId);
        a.setPositionId(posId);
        a.setCompanyId(compId);
        a.setStatus(status);
        a.setResume(resume);
        return a;
    }

    private Interview makeInterview(Integer appId, Integer stuId, Integer posId, Integer compId,
                                    LocalDateTime time, String loc, int status, String note) {
        Interview i = new Interview();
        i.setApplicationId(appId);
        i.setStudentId(stuId);
        i.setPositionId(posId);
        i.setCompanyId(compId);
        i.setInterviewTime(time);
        i.setLocation(loc);
        i.setStatus(status);
        i.setNote(note);
        return i;
    }

    private InterviewFeedback makeFeedback(Integer appId, String type, Integer uid, String uname, String content, int rating) {
        InterviewFeedback f = new InterviewFeedback();
        f.setApplicationId(appId);
        f.setFeedbackType(type);
        f.setUserId(uid);
        f.setUserName(uname);
        f.setContent(content);
        f.setRating(rating);
        return f;
    }

    private EmploymentRecord makeEmpRecord(Student s, Company c, Position p, BigDecimal salary,
                                           LocalDateTime signDate, Teacher t, String remarks) {
        EmploymentRecord r = new EmploymentRecord();
        r.setStudentId(s.getId());
        r.setStudentName(s.getName());
        r.setCompanyId(c.getId());
        r.setCompanyName(c.getCompanyName());
        r.setPositionId(p.getId());
        r.setPositionName(p.getPositionName());
        r.setSalary(salary);
        r.setSignDate(signDate);
        r.setStartDate(LocalDateTime.of(2026, 7, 1, 9, 0));
        r.setEmploymentStatus(1);
        r.setContractPeriod("3年");
        r.setTeacherId(t.getId());
        r.setTeacherName(t.getName());
        r.setRemarks(remarks);
        return r;
    }

    private StudentGuidance makeNote(Student s, Teacher t, String type, String content, int followUpStatus) {
        StudentGuidance n = new StudentGuidance();
        n.setStudentId(s.getId());
        n.setStudentName(s.getName());
        n.setTeacherId(t.getId());
        n.setTeacherName(t.getName());
        n.setGuidanceType(type);
        n.setContent(content);
        n.setFollowUpStatus(followUpStatus);
        n.setNextFollowTime(LocalDateTime.now().plusDays(7));
        return n;
    }

    private Guidance makeGuidance(String title, String category, String content, Teacher t, int views) {
        Guidance g = new Guidance();
        g.setTitle(title);
        g.setCategory(category);
        g.setContent(content);
        g.setTeacherId(t.getId());
        g.setTeacherName(t.getName());
        g.setViewCount(views);
        return g;
    }

    private EmploymentInfo makeInfo(String title, String type, String content, String authorName, int views) {
        EmploymentInfo info = new EmploymentInfo();
        info.setTitle(title);
        info.setInfoType(type);
        info.setContent(content);
        info.setAuthorName(authorName);
        info.setAuthorType("admin");
        info.setAuthorId(1);
        info.setViewCount(views);
        return info;
    }

    private Announcement makeAnnouncement(String title, String category, String content, int isTop, int views) {
        Announcement a = new Announcement();
        a.setTitle(title);
        a.setCategory(category);
        a.setContent(content);
        a.setAuthorType("admin");
        a.setAuthorId(1);
        a.setIsTop(isTop);
        a.setViewCount(views);
        return a;
    }

    private JobFair makeJobFair(String title, String desc, String loc, LocalDateTime fairTime,
                                LocalDateTime endTime, String org, String phone, int maxP, int curP) {
        JobFair jf = new JobFair();
        jf.setTitle(title);
        jf.setDescription(desc);
        jf.setLocation(loc);
        jf.setFairTime(fairTime);
        jf.setEndTime(endTime);
        jf.setOrganizer(org);
        jf.setContactPhone(phone);
        jf.setMaxParticipants(maxP);
        jf.setCurrentParticipants(curP);
        return jf;
    }

    private Message makeMessage(String name, String email, String phone, String subject, String type,
                                String content, String uType, Integer uId, String reply, String replyBy, int isReplied) {
        Message m = new Message();
        m.setName(name);
        m.setEmail(email);
        m.setPhone(phone);
        m.setSubject(subject);
        m.setType(type);
        m.setContent(content);
        m.setUserType(uType);
        m.setUserId(uId);
        m.setReply(reply);
        m.setReplyBy(replyBy);
        m.setIsReplied(isReplied);
        if (isReplied == 1) {
            m.setReplyTime(LocalDateTime.now().minusHours(4));
        }
        return m;
    }

    private Post makePost(String title, String content, String postType, String uType, Integer uId, String uName) {
        Post p = new Post();
        p.setTitle(title);
        p.setContent(content);
        p.setPostType(postType);
        p.setUserType(uType);
        p.setUserId(uId);
        p.setUserName(uName);
        p.setViewCount(120);
        return p;
    }

    private SystemLog makeLog(String username, String userType, String op, String module, String desc) {
        SystemLog l = new SystemLog();
        l.setUsername(username);
        l.setUserType(userType);
        l.setOperation(op);
        l.setModule(module);
        l.setIp("127.0.0.1");
        l.setDescription(desc);
        l.setStatus(1);
        l.setExecutionTime(15);
        return l;
    }
}
