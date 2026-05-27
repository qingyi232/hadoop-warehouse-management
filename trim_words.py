# -*- coding: utf-8 -*-
"""
精简论文字数：目标从 Word 显示 16473 降到 ~13000
策略：保留段落格式和 run 字体，只替换文本内容
"""
from docx import Document
from docx.shared import Pt
import copy, shutil, os, re
from datetime import datetime

SRC = r'F:\26毕设2\基于hadoop的仓库管理系统\2201010584-张云欣-基于Hadoop的仓库管理系统的设计与实现.docx'
BAK = SRC.replace('.docx', f'.bak2.{datetime.now().strftime("%Y%m%d-%H%M%S")}.docx')

shutil.copy2(SRC, BAK)
print(f"Backup: {BAK}")

doc = Document(SRC)

def replace_para_text(para, new_text):
    """Replace paragraph text while preserving formatting"""
    if not para.runs:
        return
    first_run = para.runs[0]
    font_props = {}
    if first_run.font.name:
        font_props['name'] = first_run.font.name
    if first_run.font.size:
        font_props['size'] = first_run.font.size
    if first_run.font.bold is not None:
        font_props['bold'] = first_run.font.bold
    if first_run.font.italic is not None:
        font_props['italic'] = first_run.font.italic
    
    east_asia = None
    rpr = first_run._element.find('.//{http://schemas.openxmlformats.org/wordprocessingml/2006/main}rFonts')
    if rpr is not None:
        east_asia = rpr.get('{http://schemas.openxmlformats.org/wordprocessingml/2006/main}eastAsia')
    
    for run in para.runs:
        run.text = ""
    para.runs[0].text = new_text
    
    for key, val in font_props.items():
        setattr(para.runs[0].font, key, val)
    
    if east_asia:
        rpr2 = para.runs[0]._element.find('.//{http://schemas.openxmlformats.org/wordprocessingml/2006/main}rFonts')
        if rpr2 is not None:
            rpr2.set('{http://schemas.openxmlformats.org/wordprocessingml/2006/main}eastAsia', east_asia)

def clear_para(para):
    """Clear paragraph text (effectively delete content but keep paragraph)"""
    for run in para.runs:
        run.text = ""

replacements = {
    # ========== 第1章 绪论 ==========
    # P039 研究背景1 - 精简
    39: "近些年来，在中国经济持续发展、电子商务领域不断拓展的推动下，物流仓储行业正处在高速发展阶段。截止到2024年底全国仓储物流企业已达10万家以上，总仓储面积超过数亿平方米，行业规模持续扩大。",
    # P040 研究背景2 - 精简
    40: "传统仓库管理存在效率受限、功能有限的缺点。很多中小型企业依然采用手工记账或Excel电子表格管理库存，不但效率低且容易出错。随着仓储规模扩大，出入库信息量急增，传统方式越来越难以应对，因此需要一套具有高效处理能力和智能分析能力的新型仓库管理系统。",
    # P041 研究背景3 - 精简
    41: "Apache Hadoop属于当前主流的分布式计算架构，依靠HDFS、HBase和Kafka等完备的生态系统实现大规模数据的高效存储和快速处理。将这些技术应用于仓储管理领域，可以从根本上解决数据规模和处理效率方面的问题。",
    # P042 研究意义 - 精简
    42: "本研究将Web开发框架和Hadoop分布式计算环境结合起来，为仓储管理领域技术革新提供了参照范例。该系统把仓库作业全流程变成数据化的闭环管理，提高了运营效率，降低了人工成本，具有较好的应用前景。",
    # P044 国外研究现状 - 精简
    44: "全球范围内仓库管理系统(WMS)研究和应用已有较长历史。SAP、Oracle等知名企业早已推出成熟商用WMS系统，具备较强的兼容性和可靠性，但部署费用和定制化难度较高。近年来，随着大数据和云计算技术的发展，Amazon的智能仓储方案引入机器人系统和基于AI的仓储管理引擎，大幅提升了作业效率。",
    # P045 国内研究现状 - 精简
    45: "国内仓储管理系统经历了从引进国外技术到自主创新的发展历程。目前富勒科技、唯智信息等企业在市场中竞争力较强。学术界方面，学者们围绕WMS核心算法、仓储布局策略、库存预测方法等课题展开研究，取得了一定成果，但将Hadoop生态系统融入仓储管理的研究仍然较少。",
    # P051-P058 论文结构安排 - 合并为1段
    51: "本论文共分为七章：第一章为导论，分析选题背景和意义，确定研究方法和技术路线；第二章介绍系统涉及的关键技术，包括Hadoop生态系统、Web开发技术栈和容器化部署技术；第三章进行系统需求分析，涵盖可行性评价、功能需求和非功能需求；第四章论述系统总体设计方案，包括架构设计、数据库设计和业务流程设计；第五章详细阐述系统各模块的实现过程；第六章进行系统测试，给出功能测试和性能测试结果；第七章总结研究成果并展望未来发展方向。",

    # ========== 第3章 需求分析 ==========
    # P084 技术可行性 - 精简
    84: "从技术架构角度来讲，本系统采用的技术栈十分成熟。Spring Boot是Java领域主流的微服务开发框架，React具备先进的前端开发能力，Hadoop生态系统提供了完善的分布式计算与存储方案。上述技术均有完善的开源社区和文档支持，技术风险可控。",
    # P086 经济可行性 - 精简
    86: "该系统以全开源技术架构为基础，避免了商业软件的高昂许可费。其运行对服务器资源需求较低，与SAP、Oracle等大型ERP系统相比具有显著的成本优势，适合中小型企业应用。",
    # P088 操作可行性 - 精简
    88: "本系统采用B/S架构，用户通过浏览器即可使用全部功能。前端使用Ant Design组件库搭建，界面布局合理、交互体验好，经简单培训即可上手。系统为不同用户角色设定了对应的功能权限，降低了误操作风险。",
    # P091-P099 功能需求 - 大幅精简
    91: "（1）数据驾驶舱：集中展示库存总额、商品种类占比、出入库单据数量、仓位容量利用率等关键指标，通过折线图、柱状图等可视化形式辅助管理决策。",
    92: "（2）入库管理：涵盖入库申请、审批处理、质量检验、存储定位等全流程。系统支持多种入库类型，自动生成入库单号，审批通过后执行上架操作并同步更新库存。",
    93: "（3）出库管理：包括出库单据生成、审核校验、物资分拣、确认交付等环节。系统根据实时库存做可用性判断，执行出库时采用FIFO算法扣减库存，并通过HBase记录操作流水。",
    94: "（4）库存管理：按存储位置、货品类别和批次号提供详细查询功能，支持库存总量分析、低存量预警和高价值商品优先展示。",
    95: "（5）库存盘点：整合全面清查、分区抽检与单品核对三种模式。员工录入实物数据后系统自动计算盈亏，审核通过后更新数据库。",
    96: "（6）基础数据管理：包括商品信息管理（SKU编码、名称、分类、定价等）和仓储库位管理（采用ABC分类法优化库存安排）。",
    97: "（7）Hadoop资源管理：实时监测Hadoop集群运行情况，支持HBase数据查询和HDFS文件浏览、解析。",
    98: "（8）报表管理：集成日、周、月周期性分析，涵盖库存总量监测、出入库记录提取、周转率评价等，报表存入HDFS分布式存储。",
    99: "（9）用户管理：提供账户创建、信息修改、权限配置、账户启用/禁用等功能。",
    # P102-P105 非功能需求 - 精简
    102: "（1）性能指标：系统响应延迟控制在3秒以内，数据库查询返回时间小于1秒，支持最多20个并发用户同时在线。",
    103: "（2）安全性：采用JWT认证进行访问控制，有效期24小时；按角色划分访问权限；用户密码采用BCrypt加密存储。",
    104: "（3）可靠性：核心业务用数据库事务保证原子性，HDFS多副本存储保障数据安全，HBase条件更新保证分布式一致性。",
    105: "（4）可维护性：采用模块化设计和多层架构，各模块低耦合；使用Docker Compose部署，便于升级和运维。",
    # P107 用例分析 - 精简
    107: "系统主要参与者包括管理员、仓储管理人员和操作员。管理员拥有最高权限，负责用户管理、系统配置和数据统计；仓储管理人员负责入库审核、出库审批、库存盘点确认等；操作员执行具体的出入库操作和盘点任务。",
    # P114 用例总结 - 精简
    114: "三种用户角色职责分明，管理员负责系统维护和数据分析，管理人员负责业务审核和运营监控，操作员执行具体业务操作。该角色设计符合仓储管理领域典型组织架构要求。",

    # ========== 第4章 系统设计 ==========
    # P124 交互界面层 - 精简
    124: "视图展示层使用React前端框架，通过Axios完成HTTP请求，用Ant Design构建UI组件，ECharts生成数据可视化图表，向用户呈现直观的操作界面。",
    # P125 业务逻辑层 - 精简
    125: "业务逻辑层用Spring Boot框架实现，控制器完成路径映射并调用服务，服务端执行具体业务逻辑，使用Spring Security和JWT技术完成身份验证和权限控制。",
    # P126 数据架构层 - 精简
    126: "数据层中，MySQL存放核心业务数据，HBase处理高频读写场景下的库存变动和交易日志，HDFS负责归档数据的长期存储，Kafka实现各模块间的异步消息传递。",
    # P127 基础设施层 - 精简
    127: "基础设施层由Hadoop集群（NameNode+DataNode）、HBase集群、ZooKeeper协调服务和Docker Compose容器编排组成。",
    # P132 功能模块说明 - 精简
    132: "系统按数据驾驶舱、业务管理、基础信息、Hadoop集群管理和系统配置五个核心模块组织。业务管理下设入库、出库、库存跟踪、盘点清查四个子模块，全方位覆盖仓储操作全流程。",
    # P149 HBase表设计说明 - 精简
    149: "本系统将MySQL关系型数据库与HBase分布式列式存储结合，应对海量库存变动数据和交易日志。HBase表结构设计详见附录表4-4和表4-5。",
    # P152 HBase设计说明 - 精简
    152: 'HBase表结构设计遵循其核心架构思想。库存表采用\u201c仓库ID+商品ID+批次号\u201d复合RowKey实现仓储维度的数据筛选；操作日志表用逆序时间戳作为RowKey前缀，优化最近记录的查询性能。',
    # P155 入库流程 - 精简
    155: "入库作业包含单据生成、审核确认、质量检验和货物上架等环节。上架后系统同步更新MySQL和HBase库存数据，并通过Kafka通知外部模块，凭证资料存入HDFS。",
    # P165 出库流程 - 精简
    165: "出库作业包括生成出库凭证、凭证审核、商品分拣和出库确认四个环节。出库凭证生成时进行实时库存校验，出库确认采用FIFO原则，同步更新MySQL和HBase数据。",
    # P174 数据流转 - 精简
    174: "系统采用多介质数据流转架构。前端通过HTTP将请求传送到Spring Boot业务层，业务层向MySQL和HBase发起联合查询或写入操作，Kafka负责异步事件分发，HDFS承担归档存储。",

    # ========== 第5章 系统实现 ==========
    # P199 入库实现1 - 精简
    199: '入库业务核心逻辑在InboundService中实现。createOrder方法使用@Transactional保证事务原子性：按\u201cIN+时间戳+随机数\u201d生成入库单号，写入主表后遍历明细列表写入从表。',
    # P200 入库实现2 - 精简
    200: "上架操作putOnShelf是入库流程的关键环节，在MySQL持久化库存的同时调用HBaseInventoryService同步到HBase，通过KafkaProducerService发送事件通知，最后归档到HDFS。",
    # P221 出库实现 - 精简
    221: "出库业务核心逻辑在OutboundService中。创建出库单时校验可用库存，不足则拒绝创建。confirmOutbound方法按FIFO原则扣减库存，同步HBase并通过Kafka通知。",
    # P225 HBase扣减 - 精简
    225: "出库扣减由deductInventory实现，借助HBase的checkAndMutate（CAS）原子操作确保并发安全：只有库存与读取值一致时才执行扣减，否则返回失败重试。",
    # P241 JWT认证 - 精简
    241: "JWT认证由JwtUtils工具类和JwtAuthenticationFilter过滤器共同实现。JwtUtils使用HMAC-SHA256算法签发令牌，载荷携带用户名和角色信息；Filter从请求头提取Token并校验，通过后将用户信息注入SecurityContext。",
    # P253 Kafka消息 - 精简
    253: "Kafka消息服务由KafkaProducerService和KafkaConsumerService协同。生产者封装入库、出库、库存变更等事件发送方法，消费者监听对应Topic执行日志入库和统计更新。",
    # P267 登录页面 - 精简
    267: "登录页面采用左右双列布局：左侧展示系统名称与图标，右侧基于Ant Design Form组件构建登录表单。提交时调用后端接口，返回JWT Token后存入localStorage完成认证。",
    # P273 数据驾驶舱 - 精简
    273: "数据驾驶舱为系统首页核心展示模块，顶部用指标卡呈现关键数据，中部以ECharts折线图展示出入库趋势，右侧饼图呈现库容利用率，底部柱状图展示库存价值TOP10商品。",
    # P277 入库管理页面 - 精简
    277: "入库管理由列表页、新建页和详情页组成。列表页展示入库编号、供应商、审核状态等字段，支持搜索和筛选；不同状态用颜色标签区分。",
    # P278 新建页 - 精简
    278: "新建页采用动态表单，用户填写仓库、供应商和采购订单号后，逐行录入商品明细，提交时调用接口完成入库单创建。",
    # P280 系统布局 - 精简
    280: "系统布局采用左导航+顶部工具栏结构。左侧按数据概况、业务办理、基础设置、大数据平台、系统配置五级菜单分组，支持折叠；顶部放置用户信息和退出按钮。",
    # P283 HBase集成 - 精简
    283: "HBase集成由HBaseConfig配置类完成。系统启动时尝试连接HBase集群，成功后自动建表；若连接失败则切换为"无HBase降级模式"，核心业务不受影响。",
    # P285 HDFS集成 - 精简
    285: "HDFS集成由HdfsConfig配置类完成。系统启动时初始化归档目录结构（inbound、outbound、stockcheck）和报表目录，各业务模块的凭证和报表自动归档到对应路径。",
    # P297 Kafka集成 - 精简
    297: "Kafka集成由KafkaConfig配置类负责，定义5个Topic并注册NewTopic（3分区单副本），通过application.yml配置连接参数，启动时自动创建Topic。",

    # ========== 第7章 总结与展望 ==========
    # P330 工作总结1 - 精简
    330: "本文使用Hadoop生态系统架构实现了一个仓储智能化管理系统。从技术架构上，使用Spring Boot做后端框架，React做前端界面，MySQL关系型数据库存储核心业务数据，HBase列式数据库处理高频读写场景，HDFS分布式文件系统完成归档存储，Kafka消息中间件实现异步通信，Docker Compose完成容器化部署。",
    # P331 工作总结2 - 精简
    331: "系统包含数据驾驶舱、入库、出库、库存、盘点、基础信息、Hadoop集群、报表、用户权限等功能模块。研发中重点攻克了MySQL与HBase双写一致性、Kafka异步事件驱动、HDFS自动归档等关键技术难题。",
    # P334 不足引言 - 精简
    334: "尽管该系统已建立起基本功能，但还存在以下不足和优化空间：",
    # P335 不足1 - 精简
    335: "（1）报表功能目前仅有日报、周报、月报三种固定模板，后续可设计灵活的报表自定义模块，支持用户自由设置内容和展示方式。",
    # P336 不足2 - 精简
    336: "（2）系统尚未与ERP、电商平台等外部系统集成，后续可开发标准化接口实现数据互通。",
    # P337 不足3 - 精简
    337: "（3）可引入机器学习技术进行库存预测和智能补货决策，提升企业运营管理水平。",
    # P338 不足4 - 精简
    338: "（4）前端移动端适配有待完善，后续可开发移动端应用以满足仓库现场管理人员的使用需求。",
    # P339 不足5 - 精简
    339: "（5）系统监控和预警功能不足，后续可加入Prometheus和Grafana等工具实现运行状态的实时监测。",
}

to_clear = [52, 53, 54, 55, 56, 57, 58]

modified_count = 0
cleared_count = 0

for i, para in enumerate(doc.paragraphs):
    if i in replacements:
        old_text = para.text.strip()
        new_text = replacements[i]
        if old_text and para.runs:
            replace_para_text(para, new_text)
            old_len = len(old_text)
            new_len = len(new_text)
            saved = old_len - new_len
            if saved > 0:
                print(f"P{i:03d}: {old_len} -> {new_len} (saved {saved})")
            else:
                print(f"P{i:03d}: {old_len} -> {new_len} (added {-saved})")
            modified_count += 1
    
    if i in to_clear:
        old_text = para.text.strip()
        if old_text and para.runs:
            old_len = len(old_text)
            clear_para(para)
            print(f"P{i:03d}: CLEARED ({old_len} chars)")
            cleared_count += 1

doc.save(SRC)
print(f"\nModified: {modified_count} paragraphs")
print(f"Cleared: {cleared_count} paragraphs")
print(f"Saved to: {SRC}")

doc2 = Document(SRC)
all_text = ""
for p in doc2.paragraphs:
    all_text += p.text + "\n"
for table in doc2.tables:
    for row in table.rows:
        for cell in row.cells:
            for p in cell.paragraphs:
                all_text += p.text + "\n"

cn_chars = len(re.findall(r'[\u4e00-\u9fff\u3000-\u303f\uff00-\uffef]', all_text))
en_words = len(re.findall(r'[a-zA-Z]+', all_text))
numbers = len(re.findall(r'\d+', all_text))
print(f"\n=== Post-modification Word Count ===")
print(f"Chinese chars: {cn_chars}")
print(f"English words: {en_words}")
print(f"Numbers: {numbers}")
print(f"Estimated Word count: {cn_chars + en_words + numbers}")
