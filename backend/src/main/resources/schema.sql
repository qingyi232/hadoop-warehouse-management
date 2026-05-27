-- 基于Hadoop的仓库管理系统 - 数据库表结构
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS hadoop_warehouse DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hadoop_warehouse;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'OPERATOR' COMMENT '角色: ADMIN-管理员 MANAGER-经理 OPERATOR-操作员',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 仓库表
CREATE TABLE IF NOT EXISTS wms_warehouse (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    warehouse_code VARCHAR(50) NOT NULL UNIQUE COMMENT '仓库编码',
    warehouse_name VARCHAR(100) NOT NULL COMMENT '仓库名称',
    address VARCHAR(255) COMMENT '地址',
    manager VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    total_area DOUBLE DEFAULT 0 COMMENT '总面积(平方米)',
    used_area DOUBLE DEFAULT 0 COMMENT '已用面积',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库表';

-- 库位表
CREATE TABLE IF NOT EXISTS wms_location (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    location_code VARCHAR(50) NOT NULL COMMENT '库位编码',
    zone_name VARCHAR(50) COMMENT '区域名称',
    zone_type VARCHAR(10) COMMENT '区域类型: A-高频 B-中频 C-低频',
    shelf_no INT COMMENT '货架号',
    layer_no INT COMMENT '层号',
    position_no INT COMMENT '位号',
    capacity DOUBLE DEFAULT 1000 COMMENT '容量',
    used_capacity DOUBLE DEFAULT 0 COMMENT '已用容量',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-停用 1-空闲 2-占用 3-满载',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_zone_type (zone_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库位表';

-- 商品表
CREATE TABLE IF NOT EXISTS wms_product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sku_code VARCHAR(50) NOT NULL UNIQUE COMMENT 'SKU编码',
    sku_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    category VARCHAR(100) COMMENT '类别',
    unit VARCHAR(20) COMMENT '单位',
    price DECIMAL(12,2) DEFAULT 0 COMMENT '单价',
    barcode VARCHAR(100) COMMENT '条码',
    specification VARCHAR(200) COMMENT '规格',
    supplier VARCHAR(200) COMMENT '供应商',
    safety_stock INT DEFAULT 0 COMMENT '安全库存',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_barcode (barcode),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 库存表
CREATE TABLE IF NOT EXISTS wms_inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    location_id BIGINT NOT NULL COMMENT '库位ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    batch_no VARCHAR(50) COMMENT '批次号',
    quantity INT NOT NULL DEFAULT 0 COMMENT '数量',
    locked_quantity INT NOT NULL DEFAULT 0 COMMENT '锁定数量',
    unit_price DECIMAL(12,2) DEFAULT 0 COMMENT '单价',
    production_date DATETIME COMMENT '生产日期',
    expiration_date DATETIME COMMENT '过期日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_warehouse_product (warehouse_id, product_id),
    INDEX idx_location (location_id),
    INDEX idx_batch (batch_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 入库单表
CREATE TABLE IF NOT EXISTS wms_inbound_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    purchase_order_no VARCHAR(50) COMMENT '采购单号',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    supplier VARCHAR(200) COMMENT '供应商',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核 1-已审核 2-收货中 3-已完成 4-已取消',
    operator VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_order_no (order_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单表';

-- 入库单明细表
CREATE TABLE IF NOT EXISTS wms_inbound_order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '入库单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    batch_no VARCHAR(50) COMMENT '批次号',
    expected_quantity INT NOT NULL DEFAULT 0 COMMENT '预期数量',
    actual_quantity INT DEFAULT 0 COMMENT '实际到货数量',
    unit_price DECIMAL(12,2) DEFAULT 0 COMMENT '单价',
    location_id BIGINT COMMENT '上架库位ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待收货 1-已收货 2-已上架 3-异常',
    production_date DATETIME COMMENT '生产日期',
    expiration_date DATETIME COMMENT '过期日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库单明细表';

-- 出库单表
CREATE TABLE IF NOT EXISTS wms_outbound_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
    sales_order_no VARCHAR(50) COMMENT '销售单号',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    customer VARCHAR(200) COMMENT '客户',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核 1-已审核 2-拣货中 3-已出库 4-已取消',
    operator VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_order_no (order_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单表';

-- 出库单明细表
CREATE TABLE IF NOT EXISTS wms_outbound_order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '出库单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    inventory_id BIGINT COMMENT '库存ID',
    batch_no VARCHAR(50) COMMENT '批次号',
    required_quantity INT NOT NULL DEFAULT 0 COMMENT '需求数量',
    picked_quantity INT DEFAULT 0 COMMENT '拣货数量',
    unit_price DECIMAL(12,2) DEFAULT 0 COMMENT '单价',
    location_id BIGINT COMMENT '库位ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待拣货 1-已拣货 2-已校验 3-异常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出库单明细表';

-- 盘点单表
CREATE TABLE IF NOT EXISTS wms_stock_check (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    check_no VARCHAR(50) NOT NULL UNIQUE COMMENT '盘点单号',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    check_type VARCHAR(20) NOT NULL COMMENT '盘点类型: FULL-全盘 ZONE-区域盘 PRODUCT-商品盘',
    target_zone VARCHAR(50) COMMENT '目标区域',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待盘点 1-盘点中 2-已完成 3-已审核',
    operator VARCHAR(50) COMMENT '操作人',
    total_items INT DEFAULT 0 COMMENT '盘点总项数',
    diff_items INT DEFAULT 0 COMMENT '差异项数',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_check_no (check_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点单表';

-- 盘点明细表
CREATE TABLE IF NOT EXISTS wms_stock_check_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    check_id BIGINT NOT NULL COMMENT '盘点单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    location_id BIGINT COMMENT '库位ID',
    inventory_id BIGINT COMMENT '库存ID',
    batch_no VARCHAR(50) COMMENT '批次号',
    system_quantity INT DEFAULT 0 COMMENT '系统库存数量',
    actual_quantity INT COMMENT '实盘数量',
    diff_quantity INT COMMENT '差异数量',
    diff_reason VARCHAR(200) COMMENT '差异原因',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待盘 1-已盘 2-有差异 3-已处理',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_check_id (check_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点明细表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    module VARCHAR(50) COMMENT '模块',
    operation VARCHAR(200) COMMENT '操作',
    method VARCHAR(200) COMMENT '方法',
    params TEXT COMMENT '参数',
    result VARCHAR(500) COMMENT '结果',
    operator VARCHAR(50) COMMENT '操作人',
    ip VARCHAR(50) COMMENT 'IP地址',
    duration BIGINT COMMENT '耗时(ms)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_operator (operator),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
