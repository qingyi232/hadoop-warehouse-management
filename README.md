# 基于Hadoop的仓库管理系统

## 项目概述

本系统是一个基于Hadoop生态的智能仓库管理系统，采用前后端分离架构，深度集成Hadoop生态组件（HBase、HDFS、Kafka、MapReduce），实现了入库、出库、盘点、库存查询等核心仓储业务功能，并通过数据驾驶舱实现可视化数据分析。

## 技术栈

### 后端
- **Spring Boot 2.7** - 微服务框架
- **Spring Security + JWT** - 安全认证与RBAC权限控制
- **MyBatis Plus** - ORM框架
- **MySQL** - 关系型数据库（业务数据）
- **HBase 2.4** - 分布式列式数据库（实时库存+操作流水）
- **HDFS (Hadoop 3.3)** - 分布式文件存储（历史归档+报表）
- **Kafka** - 消息队列（实时操作数据采集与分发）
- **Spring Kafka** - Kafka生产者/消费者集成

### 前端
- **React 18** - 前端框架
- **Ant Design 5** - UI组件库
- **ECharts** - 数据可视化
- **React Router 6** - 路由管理
- **Axios** - HTTP客户端
- **Vite** - 构建工具

### 基础设施
- **Docker Compose** - 一键部署Hadoop集群（NameNode + 2 DataNode + HBase + ZooKeeper + Kafka + MySQL）

## 功能模块

| 模块 | 功能说明 |
|------|---------|
| 数据驾驶舱 | 总库存价值、今日出入库量、库容使用率、出入库趋势图、库存价值TOP10 |
| 入库管理 | 创建入库单、审核、收货校验、ABC分类库位推荐、上架→MySQL+HBase双写+Kafka事件+HDFS归档 |
| 出库管理 | 创建出库单、审核、订单驱动拣货、扫码校验、确认出库→HBase原子扣减+Kafka事件+HDFS归档 |
| 库存盘点 | 全盘/区域盘/商品盘、实盘录入、差异报告、审核调整→HBase同步+Kafka事件+HDFS归档 |
| 库存查询 | MySQL实时库存查询 + HBase库存历史变更查询 |
| Hadoop平台 | 集群状态监控（HBase/HDFS/Kafka）、HDFS文件浏览器、HBase操作流水查询 |
| 报表管理 | 日报/周报/月报定时生成、库存周转率分析、报表归档到HDFS |
| 商品管理 | 商品CRUD、条码管理、安全库存设定 |
| 仓库管理 | 仓库CRUD、库位管理（ABC分类法） |
| 用户管理 | 用户CRUD、RBAC角色（管理员/经理/操作员）、状态启停、密码重置 |
| 审计日志 | AOP切面全局记录→MySQL持久化+Kafka消息分发+HDFS归档 |

## Hadoop生态集成详情

### 数据流转架构
```
操作请求 → Spring Boot → MySQL(业务数据持久化)
                      → HBase(实时库存+操作流水写入)
                      → Kafka(事件消息发布)
                            ↓
                      Kafka Consumer → HBase(流水表写入)
                                    → HDFS(操作日志归档)
                            ↓
                      定时任务(Scheduled) → 报表生成 → HDFS(/warehouse/reports/)
```

### Kafka Topics
| Topic | 用途 |
|-------|------|
| warehouse-inbound | 入库事件（上架完成时发送） |
| warehouse-outbound | 出库事件（确认出库时发送） |
| warehouse-inventory | 库存变更事件 |
| warehouse-stockcheck | 盘点事件 |
| warehouse-operation-log | 操作日志（AOP切面发送） |

### HDFS目录结构
```
/warehouse/
├── archive/
│   ├── inbound/     # 入库单归档 (按日期组织)
│   ├── outbound/    # 出库单归档
│   └── stockcheck/  # 盘点单归档
├── reports/
│   ├── daily/       # 日报
│   ├── weekly/      # 周报
│   └── monthly/     # 月报
└── logs/            # 操作日志归档
```

## 快速开始

### 方式一：Docker Compose一键部署（推荐）

```bash
# 1. 启动Hadoop生态全部组件
docker-compose up -d

# 2. 等待所有服务就绪（约1-2分钟）
docker-compose ps

# 3. 启动后端
cd backend
mvn spring-boot:run

# 4. 启动前端
cd frontend
npm install
npm run dev
```

### 方式二：手动部署

#### 环境要求
- JDK 11+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0
- Hadoop 3.3 (HDFS + YARN)
- HBase 2.4
- ZooKeeper 3.8
- Kafka 3.6

#### 步骤
```bash
# 1. 数据库初始化
mysql -u root -p < backend/src/main/resources/schema.sql

# 2. 确保Hadoop/HBase/ZooKeeper/Kafka已启动

# 3. 启动后端 (localhost:8088)
cd backend && mvn spring-boot:run

# 4. 启动前端 (localhost:3000)
cd frontend && npm install && npm run dev
```

### 访问系统
打开浏览器访问 http://localhost:3000

默认账户（由DataInitializer自动创建，密码通过BCrypt加密）：
| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| manager | admin123 | 仓库经理 |
| operator | admin123 | 操作员 |

### Web管理面板
| 组件 | 地址 |
|------|------|
| HDFS NameNode UI | http://localhost:9870 |
| HBase Master UI | http://localhost:16010 |

## 项目结构

```
├── docker-compose.yml                # Docker一键部署
├── backend/                          # 后端项目
│   ├── pom.xml                       # Maven依赖
│   └── src/main/
│       ├── java/com/warehouse/
│       │   ├── WarehouseApplication.java
│       │   ├── common/               # 通用类（Result/异常处理）
│       │   ├── config/               # 配置
│       │   │   ├── HBaseConfig.java   # HBase连接+自动建表
│       │   │   ├── HdfsConfig.java    # HDFS连接+目录初始化
│       │   │   ├── KafkaConfig.java   # Kafka Topics定义
│       │   │   ├── MybatisPlusConfig  # MyBatis分页+自动填充
│       │   │   ├── CorsConfig.java    # 跨域配置
│       │   │   └── DataInitializer    # 启动初始化用户
│       │   ├── security/             # JWT + Spring Security + RBAC
│       │   ├── entity/               # 11个实体类
│       │   ├── mapper/               # 10个MyBatis Mapper
│       │   ├── service/              # 业务逻辑层
│       │   │   ├── HBaseInventoryService  # HBase库存读写(check-and-put)
│       │   │   ├── HBaseFlowService       # HBase操作流水记录
│       │   │   ├── HdfsArchiveService     # HDFS归档服务
│       │   │   ├── KafkaProducerService   # Kafka消息生产者
│       │   │   ├── KafkaConsumerService   # Kafka消息消费者
│       │   │   ├── ReportService          # 报表生成(日报/周报/月报)
│       │   │   ├── InboundService         # 入库(集成HBase+Kafka+HDFS)
│       │   │   ├── OutboundService        # 出库(集成HBase+Kafka+HDFS)
│       │   │   ├── StockCheckService      # 盘点(集成HBase+Kafka+HDFS)
│       │   │   └── ...                    # 其他服务
│       │   ├── controller/           # REST控制器
│       │   │   ├── HadoopController   # Hadoop状态/HBase查询/HDFS浏览
│       │   │   ├── ReportController   # 报表生成API
│       │   │   └── ...                # 业务控制器
│       │   ├── dto/                  # 数据传输对象
│       │   └── aspect/               # AOP切面(MySQL+Kafka双写日志)
│       └── resources/
│           ├── application.yml       # 应用配置(含Kafka/HBase/HDFS)
│           └── schema.sql            # MySQL初始化
├── frontend/                         # 前端项目
│   └── src/
│       └── pages/
│           ├── Dashboard.jsx         # 数据驾驶舱(ECharts)
│           ├── hadoop/               # Hadoop平台
│           │   ├── HadoopStatus.jsx   # 集群状态+HDFS浏览器
│           │   ├── HBaseFlows.jsx     # HBase操作流水查询
│           │   └── ReportPage.jsx     # 报表管理
│           ├── inbound/              # 入库管理
│           ├── outbound/             # 出库管理
│           ├── inventory/            # 库存查询
│           ├── stockcheck/           # 库存盘点
│           ├── base/                 # 基础数据(商品/仓库/库位)
│           └── system/               # 系统管理(用户)
└── README.md
```

## HBase数据模型

### 库存表 (wms_inventory)
- **RowKey**: `warehouse_id(6位)#sku_id(6位)#batch_id`
- **info列族** (maxVersions=1): 实时库存数据（warehouse_id, location_id, product_id, batch_no, quantity, locked_quantity, unit_price, update_time）
- **history列族** (maxVersions=100): 库存变更历史（change_时间戳=变更详情, deduct_时间戳=扣减详情）

### 操作流水表 (wms_operation_flow)
- **RowKey**: `reverse_timestamp(19位)#operation_id`（天然按时间倒序排列）
- **detail列族**: operation_type, operation_id, order_no, warehouse_id, product_id, batch_no, quantity, operator, timestamp

## 系统架构

```
┌─────────────┐     ┌──────────────────┐     ┌─────────────┐
│  React前端   │────▶│  Spring Boot后端  │────▶│   MySQL     │
│  Ant Design  │     │  Spring Security │     │  (业务数据)  │
│  ECharts     │     │  JWT + RBAC     │     └─────────────┘
└─────────────┘     │  AOP审计日志     │     ┌─────────────┐
                    │  RESTful API     │────▶│   HBase     │
                    └────────┬─────────┘     │  (实时库存)  │
                             │               │  (操作流水)  │
                    ┌────────▼─────────┐     └─────────────┘
                    │     Kafka        │     ┌─────────────┐
                    │  (消息队列)       │────▶│   HDFS      │
                    │  5个业务Topic    │     │  (历史归档)  │
                    └──────────────────┘     │  (报表存储)  │
                                             │  (日志归档)  │
                                             └─────────────┘
```
