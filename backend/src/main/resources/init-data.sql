SET NAMES utf8mb4;
USE hadoop_warehouse;

-- ==================== 基础数据 ====================

-- 仓库数据
INSERT INTO wms_warehouse (warehouse_code, warehouse_name, address, manager, phone, total_area) VALUES
('WH001', '华东主仓', '安徽省合肥市经开区', '张三', '13800138001', 5000),
('WH002', '华南分仓', '广东省广州市天河区', '李四', '13800138002', 3000);

-- 库位数据
INSERT INTO wms_location (warehouse_id, location_code, zone_name, zone_type, shelf_no, layer_no, position_no, capacity) VALUES
(1, 'A-01-01-01', 'A区', 'A', 1, 1, 1, 500),
(1, 'A-01-01-02', 'A区', 'A', 1, 1, 2, 500),
(1, 'A-01-02-01', 'A区', 'A', 1, 2, 1, 500),
(1, 'B-01-01-01', 'B区', 'B', 1, 1, 1, 800),
(1, 'B-01-01-02', 'B区', 'B', 1, 1, 2, 800),
(1, 'B-01-02-01', 'B区', 'B', 1, 2, 1, 800),
(1, 'C-01-01-01', 'C区', 'C', 1, 1, 1, 1000),
(1, 'C-01-01-02', 'C区', 'C', 1, 1, 2, 1000),
(2, 'A-01-01-01', 'A区', 'A', 1, 1, 1, 500),
(2, 'A-01-01-02', 'A区', 'A', 1, 1, 2, 500),
(2, 'B-01-01-01', 'B区', 'B', 1, 1, 1, 800),
(2, 'C-01-01-01', 'C区', 'C', 1, 1, 1, 1000);

-- 商品数据
INSERT INTO wms_product (sku_code, sku_name, category, unit, price, barcode, specification, supplier, safety_stock) VALUES
('SKU001', '联想ThinkPad笔记本电脑', '电子产品', '台', 5999.00, '6901234567001', '14英寸/i5/16G/512G', '联想集团', 50),
('SKU002', '华为Mate60手机', '电子产品', '台', 4999.00, '6901234567002', '256GB/黑色', '华为技术', 100),
('SKU003', 'A4复印纸', '办公用品', '箱', 89.00, '6901234567003', '70g/500张/包*5包', '得力集团', 200),
('SKU004', '矿泉水', '食品饮料', '箱', 28.00, '6901234567004', '550ml*24瓶', '农夫山泉', 500),
('SKU005', '工业螺丝', '五金配件', '箱', 150.00, '6901234567005', 'M8*25/1000粒/箱', '永年标准件', 300),
('SKU006', '防护口罩', '劳保用品', '箱', 120.00, '6901234567006', 'N95/50只/盒*10盒', '3M中国', 200),
('SKU007', '液晶显示器', '电子产品', '台', 1299.00, '6901234567007', '27英寸/2K/IPS', 'AOC冠捷', 30),
('SKU008', '办公椅', '办公家具', '把', 899.00, '6901234567008', '人体工学/网布', '西昊家具', 20);

-- 库存数据
INSERT INTO wms_inventory (warehouse_id, location_id, product_id, batch_no, quantity, locked_quantity, unit_price) VALUES
(1, 1, 1, 'B20240101', 30, 0, 5999.00),
(1, 2, 2, 'B20240102', 80, 0, 4999.00),
(1, 3, 3, 'B20240103', 150, 0, 89.00),
(1, 4, 4, 'B20240104', 400, 0, 28.00),
(1, 5, 5, 'B20240105', 250, 0, 150.00),
(1, 6, 6, 'B20240106', 180, 0, 120.00),
(1, 7, 7, 'B20240107', 25, 0, 1299.00),
(1, 8, 8, 'B20240108', 15, 0, 899.00),
(2, 9, 1, 'B20240201', 20, 0, 5999.00),
(2, 10, 2, 'B20240202', 60, 0, 4999.00),
(2, 11, 4, 'B20240204', 300, 0, 28.00),
(2, 12, 5, 'B20240205', 200, 0, 150.00);

-- 更新库位状态（部分占用）
UPDATE wms_location SET status = 2, used_capacity = 200 WHERE id IN (1, 2, 3, 4, 5, 6, 9, 10);
UPDATE wms_location SET status = 3, used_capacity = 1000 WHERE id IN (7);
UPDATE wms_location SET status = 2, used_capacity = 300 WHERE id IN (8, 11, 12);

-- 更新仓库已用面积
UPDATE wms_warehouse SET used_area = 3200 WHERE id = 1;
UPDATE wms_warehouse SET used_area = 1500 WHERE id = 2;

-- ==================== 入库单数据（近30天） ====================
INSERT INTO wms_inbound_order (order_no, purchase_order_no, warehouse_id, supplier, status, operator, remark, create_time) VALUES
('IN202602080001', 'PO20260208001', 1, '联想集团', 3, 'admin', '联想笔记本到货', DATE_SUB(NOW(), INTERVAL 29 DAY)),
('IN202602090001', 'PO20260209001', 1, '华为技术', 3, 'admin', '华为手机到货', DATE_SUB(NOW(), INTERVAL 28 DAY)),
('IN202602100001', 'PO20260210001', 2, '联想集团', 3, 'admin', '华南分仓补货', DATE_SUB(NOW(), INTERVAL 27 DAY)),
('IN202602110001', 'PO20260211001', 1, '得力集团', 3, 'operator', '办公用品入库', DATE_SUB(NOW(), INTERVAL 26 DAY)),
('IN202602120001', 'PO20260212001', 1, '农夫山泉', 3, 'operator', '饮用水入库', DATE_SUB(NOW(), INTERVAL 25 DAY)),
('IN202602120002', 'PO20260212002', 2, '华为技术', 3, 'admin', '华南手机补货', DATE_SUB(NOW(), INTERVAL 25 DAY)),
('IN202602130001', 'PO20260213001', 1, '永年标准件', 3, 'admin', '五金配件入库', DATE_SUB(NOW(), INTERVAL 24 DAY)),
('IN202602140001', 'PO20260214001', 1, '3M中国', 3, 'operator', '劳保用品入库', DATE_SUB(NOW(), INTERVAL 23 DAY)),
('IN202602150001', 'PO20260215001', 1, 'AOC冠捷', 3, 'admin', '显示器到货', DATE_SUB(NOW(), INTERVAL 22 DAY)),
('IN202602150002', 'PO20260215002', 2, '农夫山泉', 3, 'operator', '华南饮用水', DATE_SUB(NOW(), INTERVAL 22 DAY)),
('IN202602160001', 'PO20260216001', 1, '西昊家具', 3, 'admin', '办公椅入库', DATE_SUB(NOW(), INTERVAL 21 DAY)),
('IN202602170001', 'PO20260217001', 1, '联想集团', 3, 'admin', '笔记本补货', DATE_SUB(NOW(), INTERVAL 20 DAY)),
('IN202602180001', 'PO20260218001', 2, '永年标准件', 3, 'operator', '五金配件入库', DATE_SUB(NOW(), INTERVAL 19 DAY)),
('IN202602190001', 'PO20260219001', 1, '华为技术', 3, 'admin', '手机补货', DATE_SUB(NOW(), INTERVAL 18 DAY)),
('IN202602200001', 'PO20260220001', 1, '得力集团', 3, 'operator', 'A4纸入库', DATE_SUB(NOW(), INTERVAL 17 DAY)),
('IN202602200002', 'PO20260220002', 1, '农夫山泉', 3, 'admin', '饮用水补货', DATE_SUB(NOW(), INTERVAL 17 DAY)),
('IN202602210001', 'PO20260221001', 2, '联想集团', 3, 'admin', '华南笔记本', DATE_SUB(NOW(), INTERVAL 16 DAY)),
('IN202602220001', 'PO20260222001', 1, '3M中国', 3, 'operator', '口罩补货', DATE_SUB(NOW(), INTERVAL 15 DAY)),
('IN202602230001', 'PO20260223001', 1, 'AOC冠捷', 3, 'admin', '显示器补货', DATE_SUB(NOW(), INTERVAL 14 DAY)),
('IN202602240001', 'PO20260224001', 1, '华为技术', 3, 'admin', '手机入库', DATE_SUB(NOW(), INTERVAL 13 DAY)),
('IN202602240002', 'PO20260224002', 2, '华为技术', 3, 'operator', '华南手机', DATE_SUB(NOW(), INTERVAL 13 DAY)),
('IN202602250001', 'PO20260225001', 1, '西昊家具', 3, 'admin', '办公椅补货', DATE_SUB(NOW(), INTERVAL 12 DAY)),
('IN202602260001', 'PO20260226001', 1, '联想集团', 3, 'operator', '笔记本入库', DATE_SUB(NOW(), INTERVAL 11 DAY)),
('IN202602270001', 'PO20260227001', 1, '得力集团', 3, 'admin', '办公用品', DATE_SUB(NOW(), INTERVAL 10 DAY)),
('IN202602270002', 'PO20260227002', 2, '农夫山泉', 3, 'admin', '华南饮用水', DATE_SUB(NOW(), INTERVAL 10 DAY)),
('IN202602280001', 'PO20260228001', 1, '永年标准件', 3, 'operator', '螺丝入库', DATE_SUB(NOW(), INTERVAL 9 DAY)),
('IN202603010001', 'PO20260301001', 1, '华为技术', 3, 'admin', '手机入库', DATE_SUB(NOW(), INTERVAL 8 DAY)),
('IN202603020001', 'PO20260302001', 1, '联想集团', 3, 'admin', '笔记本入库', DATE_SUB(NOW(), INTERVAL 7 DAY)),
('IN202603020002', 'PO20260302002', 2, '3M中国', 3, 'operator', '华南口罩', DATE_SUB(NOW(), INTERVAL 7 DAY)),
('IN202603030001', 'PO20260303001', 1, 'AOC冠捷', 3, 'admin', '显示器入库', DATE_SUB(NOW(), INTERVAL 6 DAY)),
('IN202603040001', 'PO20260304001', 1, '农夫山泉', 3, 'operator', '饮用水入库', DATE_SUB(NOW(), INTERVAL 5 DAY)),
('IN202603050001', 'PO20260305001', 1, '华为技术', 3, 'admin', '手机到货', DATE_SUB(NOW(), INTERVAL 4 DAY)),
('IN202603050002', 'PO20260305002', 2, '永年标准件', 3, 'admin', '五金入库', DATE_SUB(NOW(), INTERVAL 4 DAY)),
('IN202603060001', 'PO20260306001', 1, '得力集团', 3, 'operator', 'A4纸入库', DATE_SUB(NOW(), INTERVAL 3 DAY)),
('IN202603070001', 'PO20260307001', 1, '联想集团', 3, 'admin', '笔记本补货', DATE_SUB(NOW(), INTERVAL 2 DAY)),
('IN202603070002', 'PO20260307002', 1, '西昊家具', 3, 'admin', '办公椅', DATE_SUB(NOW(), INTERVAL 2 DAY)),
('IN202603080001', 'PO20260308001', 1, '华为技术', 3, 'admin', '手机入库', DATE_SUB(NOW(), INTERVAL 1 DAY)),
('IN202603080002', 'PO20260308002', 2, '联想集团', 3, 'operator', '华南笔记本', DATE_SUB(NOW(), INTERVAL 1 DAY)),
('IN202603090001', 'PO20260309001', 1, '3M中国', 1, 'admin', '口罩入库-待收货', NOW()),
('IN202603090002', 'PO20260309002', 1, 'AOC冠捷', 0, 'operator', '显示器-待审核', NOW()),
('IN202603090003', 'PO20260309003', 2, '农夫山泉', 3, 'admin', '华南饮用水', NOW());

-- 入库明细
INSERT INTO wms_inbound_order_item (order_id, product_id, batch_no, expected_quantity, actual_quantity, unit_price, location_id, status) VALUES
(1, 1, 'B20260208', 10, 10, 5999.00, 1, 2),
(2, 2, 'B20260209', 30, 30, 4999.00, 2, 2),
(3, 1, 'B20260210', 10, 10, 5999.00, 9, 2),
(4, 3, 'B20260211', 50, 50, 89.00, 3, 2),
(5, 4, 'B20260212', 100, 100, 28.00, 4, 2),
(6, 2, 'B20260212', 20, 20, 4999.00, 10, 2),
(7, 5, 'B20260213', 80, 80, 150.00, 5, 2),
(8, 6, 'B20260214', 60, 60, 120.00, 6, 2),
(9, 7, 'B20260215', 10, 10, 1299.00, 7, 2),
(10, 4, 'B20260215', 80, 80, 28.00, 11, 2),
(11, 8, 'B20260216', 8, 8, 899.00, 8, 2),
(12, 1, 'B20260217', 8, 8, 5999.00, 1, 2),
(13, 5, 'B20260218', 60, 60, 150.00, 12, 2),
(14, 2, 'B20260219', 20, 20, 4999.00, 2, 2),
(15, 3, 'B20260220', 40, 40, 89.00, 3, 2),
(16, 4, 'B20260220', 80, 80, 28.00, 4, 2),
(17, 1, 'B20260221', 8, 8, 5999.00, 9, 2),
(18, 6, 'B20260222', 40, 40, 120.00, 6, 2),
(19, 7, 'B20260223', 8, 8, 1299.00, 7, 2),
(20, 2, 'B20260224', 15, 15, 4999.00, 2, 2),
(21, 2, 'B20260224', 15, 15, 4999.00, 10, 2),
(22, 8, 'B20260225', 5, 5, 899.00, 8, 2),
(23, 1, 'B20260226', 6, 6, 5999.00, 1, 2),
(24, 3, 'B20260227', 30, 30, 89.00, 3, 2),
(25, 4, 'B20260227', 60, 60, 28.00, 11, 2),
(26, 5, 'B20260228', 50, 50, 150.00, 5, 2),
(27, 2, 'B20260301', 25, 25, 4999.00, 2, 2),
(28, 1, 'B20260302', 5, 5, 5999.00, 1, 2),
(29, 6, 'B20260302', 30, 30, 120.00, 12, 2),
(30, 7, 'B20260303', 6, 6, 1299.00, 7, 2),
(31, 4, 'B20260304', 90, 90, 28.00, 4, 2),
(32, 2, 'B20260305', 18, 18, 4999.00, 2, 2),
(33, 5, 'B20260305', 40, 40, 150.00, 12, 2),
(34, 3, 'B20260306', 35, 35, 89.00, 3, 2),
(35, 1, 'B20260307', 7, 7, 5999.00, 1, 2),
(36, 8, 'B20260307', 4, 4, 899.00, 8, 2),
(37, 2, 'B20260308', 20, 20, 4999.00, 2, 2),
(38, 1, 'B20260308', 6, 6, 5999.00, 9, 2),
(39, 6, 'B20260309', 20, 0, 120.00, NULL, 0),
(40, 7, 'B20260309', 5, 0, 1299.00, NULL, 0),
(41, 4, 'B20260309', 50, 50, 28.00, 11, 2);

-- ==================== 出库单数据（近30天） ====================
INSERT INTO wms_outbound_order (order_no, sales_order_no, warehouse_id, customer, status, operator, remark, create_time) VALUES
('OUT202602090001', 'SO20260209001', 1, '合肥科技公司', 3, 'admin', '笔记本出库', DATE_SUB(NOW(), INTERVAL 28 DAY)),
('OUT202602100001', 'SO20260210001', 1, '安徽教育集团', 3, 'operator', '办公用品出库', DATE_SUB(NOW(), INTERVAL 27 DAY)),
('OUT202602110001', 'SO20260211001', 2, '广州贸易公司', 3, 'admin', '华南出库', DATE_SUB(NOW(), INTERVAL 26 DAY)),
('OUT202602120001', 'SO20260212001', 1, '合肥医院', 3, 'operator', '口罩出库', DATE_SUB(NOW(), INTERVAL 25 DAY)),
('OUT202602130001', 'SO20260213001', 1, '安徽大学', 3, 'admin', '显示器出库', DATE_SUB(NOW(), INTERVAL 24 DAY)),
('OUT202602140001', 'SO20260214001', 1, '合肥工厂', 3, 'operator', '五金出库', DATE_SUB(NOW(), INTERVAL 23 DAY)),
('OUT202602150001', 'SO20260215001', 2, '深圳科技', 3, 'admin', '华南出库', DATE_SUB(NOW(), INTERVAL 22 DAY)),
('OUT202602160001', 'SO20260216001', 1, '安徽物流', 3, 'admin', '饮用水出库', DATE_SUB(NOW(), INTERVAL 21 DAY)),
('OUT202602170001', 'SO20260217001', 1, '合肥银行', 3, 'operator', '办公椅出库', DATE_SUB(NOW(), INTERVAL 20 DAY)),
('OUT202602180001', 'SO20260218001', 1, '安徽电信', 3, 'admin', '手机出库', DATE_SUB(NOW(), INTERVAL 19 DAY)),
('OUT202602190001', 'SO20260219001', 2, '广州医院', 3, 'operator', '口罩出库', DATE_SUB(NOW(), INTERVAL 18 DAY)),
('OUT202602200001', 'SO20260220001', 1, '合肥超市', 3, 'admin', '饮用水出库', DATE_SUB(NOW(), INTERVAL 17 DAY)),
('OUT202602210001', 'SO20260221001', 1, '安徽建筑', 3, 'admin', '五金出库', DATE_SUB(NOW(), INTERVAL 16 DAY)),
('OUT202602220001', 'SO20260222001', 1, '合肥学校', 3, 'operator', '办公用品', DATE_SUB(NOW(), INTERVAL 15 DAY)),
('OUT202602220002', 'SO20260222002', 2, '东莞工厂', 3, 'admin', '华南出库', DATE_SUB(NOW(), INTERVAL 15 DAY)),
('OUT202602230001', 'SO20260223001', 1, '安徽医药', 3, 'admin', '口罩出库', DATE_SUB(NOW(), INTERVAL 14 DAY)),
('OUT202602240001', 'SO20260224001', 1, '合肥政府', 3, 'operator', '笔记本出库', DATE_SUB(NOW(), INTERVAL 13 DAY)),
('OUT202602250001', 'SO20260225001', 1, '安徽移动', 3, 'admin', '手机出库', DATE_SUB(NOW(), INTERVAL 12 DAY)),
('OUT202602260001', 'SO20260226001', 2, '广州学校', 3, 'admin', '办公用品', DATE_SUB(NOW(), INTERVAL 11 DAY)),
('OUT202602270001', 'SO20260227001', 1, '合肥酒店', 3, 'operator', '饮用水出库', DATE_SUB(NOW(), INTERVAL 10 DAY)),
('OUT202602280001', 'SO20260228001', 1, '安徽地产', 3, 'admin', '显示器出库', DATE_SUB(NOW(), INTERVAL 9 DAY)),
('OUT202603010001', 'SO20260301001', 1, '合肥科技公司', 3, 'admin', '笔记本出库', DATE_SUB(NOW(), INTERVAL 8 DAY)),
('OUT202603010002', 'SO20260301002', 2, '深圳贸易', 3, 'operator', '华南出库', DATE_SUB(NOW(), INTERVAL 8 DAY)),
('OUT202603020001', 'SO20260302001', 1, '安徽电力', 3, 'admin', '办公椅出库', DATE_SUB(NOW(), INTERVAL 7 DAY)),
('OUT202603030001', 'SO20260303001', 1, '合肥医院', 3, 'operator', '口罩出库', DATE_SUB(NOW(), INTERVAL 6 DAY)),
('OUT202603040001', 'SO20260304001', 1, '安徽大学', 3, 'admin', '手机出库', DATE_SUB(NOW(), INTERVAL 5 DAY)),
('OUT202603040002', 'SO20260304002', 2, '广州超市', 3, 'admin', '饮用水出库', DATE_SUB(NOW(), INTERVAL 5 DAY)),
('OUT202603050001', 'SO20260305001', 1, '合肥工厂', 3, 'operator', '五金出库', DATE_SUB(NOW(), INTERVAL 4 DAY)),
('OUT202603060001', 'SO20260306001', 1, '安徽物流', 3, 'admin', '办公用品', DATE_SUB(NOW(), INTERVAL 3 DAY)),
('OUT202603070001', 'SO20260307001', 1, '合肥银行', 3, 'admin', '显示器出库', DATE_SUB(NOW(), INTERVAL 2 DAY)),
('OUT202603070002', 'SO20260307002', 2, '广州医院', 3, 'operator', '口罩出库', DATE_SUB(NOW(), INTERVAL 2 DAY)),
('OUT202603080001', 'SO20260308001', 1, '安徽电信', 3, 'admin', '手机出库', DATE_SUB(NOW(), INTERVAL 1 DAY)),
('OUT202603090001', 'SO20260309001', 1, '合肥超市', 1, 'operator', '饮用水-已审核', NOW()),
('OUT202603090002', 'SO20260309002', 1, '安徽建筑', 0, 'admin', '五金-待审核', NOW()),
('OUT202603090003', 'SO20260309003', 2, '深圳科技', 2, 'admin', '拣货中', NOW());

-- 出库明细
INSERT INTO wms_outbound_order_item (order_id, product_id, inventory_id, batch_no, required_quantity, picked_quantity, unit_price, location_id, status) VALUES
(1, 1, 1, 'B20240101', 3, 3, 5999.00, 1, 2),
(2, 3, 3, 'B20240103', 20, 20, 89.00, 3, 2),
(3, 2, 10, 'B20240202', 5, 5, 4999.00, 10, 2),
(4, 6, 6, 'B20240106', 15, 15, 120.00, 6, 2),
(5, 7, 7, 'B20240107', 3, 3, 1299.00, 7, 2),
(6, 5, 5, 'B20240105', 30, 30, 150.00, 5, 2),
(7, 1, 9, 'B20240201', 4, 4, 5999.00, 9, 2),
(8, 4, 4, 'B20240104', 50, 50, 28.00, 4, 2),
(9, 8, 8, 'B20240108', 2, 2, 899.00, 8, 2),
(10, 2, 2, 'B20240102', 10, 10, 4999.00, 2, 2),
(11, 6, 6, 'B20240106', 10, 10, 120.00, 6, 2),
(12, 4, 4, 'B20240104', 40, 40, 28.00, 4, 2),
(13, 5, 5, 'B20240105', 25, 25, 150.00, 5, 2),
(14, 3, 3, 'B20240103', 15, 15, 89.00, 3, 2),
(15, 4, 11, 'B20240204', 30, 30, 28.00, 11, 2),
(16, 6, 6, 'B20240106', 12, 12, 120.00, 6, 2),
(17, 1, 1, 'B20240101', 2, 2, 5999.00, 1, 2),
(18, 2, 2, 'B20240102', 8, 8, 4999.00, 2, 2),
(19, 3, 3, 'B20240103', 10, 10, 89.00, 3, 2),
(20, 4, 4, 'B20240104', 35, 35, 28.00, 4, 2),
(21, 7, 7, 'B20240107', 2, 2, 1299.00, 7, 2),
(22, 1, 1, 'B20240101', 3, 3, 5999.00, 1, 2),
(23, 5, 12, 'B20240205', 20, 20, 150.00, 12, 2),
(24, 8, 8, 'B20240108', 1, 1, 899.00, 8, 2),
(25, 6, 6, 'B20240106', 10, 10, 120.00, 6, 2),
(26, 2, 2, 'B20240102', 12, 12, 4999.00, 2, 2),
(27, 4, 11, 'B20240204', 25, 25, 28.00, 11, 2),
(28, 5, 5, 'B20240105', 20, 20, 150.00, 5, 2),
(29, 3, 3, 'B20240103', 12, 12, 89.00, 3, 2),
(30, 7, 7, 'B20240107', 2, 2, 1299.00, 7, 2),
(31, 6, 6, 'B20240106', 8, 8, 120.00, 6, 2),
(32, 2, 10, 'B20240202', 6, 6, 4999.00, 10, 2),
(33, 4, 4, 'B20240104', 20, 0, 28.00, 4, 0),
(34, 5, 5, 'B20240105', 15, 0, 150.00, 5, 0),
(35, 2, 2, 'B20240102', 5, 0, 4999.00, 2, 1);

-- ==================== 盘点单数据 ====================
INSERT INTO wms_stock_check (check_no, warehouse_id, check_type, target_zone, status, operator, total_items, diff_items, remark, create_time) VALUES
('CK202602150001', 1, 'ZONE', 'A区', 3, 'admin', 3, 1, 'A区月度盘点', DATE_SUB(NOW(), INTERVAL 22 DAY)),
('CK202602200001', 1, 'ZONE', 'B区', 3, 'operator', 3, 0, 'B区月度盘点', DATE_SUB(NOW(), INTERVAL 17 DAY)),
('CK202602250001', 2, 'FULL', NULL, 3, 'admin', 4, 1, '华南分仓全盘', DATE_SUB(NOW(), INTERVAL 12 DAY)),
('CK202603010001', 1, 'ZONE', 'C区', 3, 'admin', 2, 0, 'C区盘点', DATE_SUB(NOW(), INTERVAL 8 DAY)),
('CK202603050001', 1, 'PRODUCT', NULL, 3, 'operator', 2, 1, '电子产品抽盘', DATE_SUB(NOW(), INTERVAL 4 DAY)),
('CK202603090001', 1, 'FULL', NULL, 1, 'admin', 8, 0, '月初全盘-进行中', NOW());

-- 盘点明细
INSERT INTO wms_stock_check_item (check_id, product_id, location_id, inventory_id, batch_no, system_quantity, actual_quantity, diff_quantity, diff_reason, status) VALUES
(1, 1, 1, 1, 'B20240101', 30, 30, 0, NULL, 1),
(1, 2, 2, 2, 'B20240102', 80, 78, -2, '破损报废', 2),
(1, 3, 3, 3, 'B20240103', 150, 150, 0, NULL, 1),
(2, 4, 4, 4, 'B20240104', 400, 400, 0, NULL, 1),
(2, 5, 5, 5, 'B20240105', 250, 250, 0, NULL, 1),
(2, 6, 6, 6, 'B20240106', 180, 180, 0, NULL, 1),
(3, 1, 9, 9, 'B20240201', 20, 20, 0, NULL, 1),
(3, 2, 10, 10, 'B20240202', 60, 59, -1, '盘亏', 2),
(3, 4, 11, 11, 'B20240204', 300, 300, 0, NULL, 1),
(3, 5, 12, 12, 'B20240205', 200, 200, 0, NULL, 1),
(4, 7, 7, 7, 'B20240107', 25, 25, 0, NULL, 1),
(4, 8, 8, 8, 'B20240108', 15, 15, 0, NULL, 1),
(5, 1, 1, 1, 'B20240101', 30, 29, -1, '数量偏差', 2),
(5, 7, 7, 7, 'B20240107', 25, 25, 0, NULL, 1),
(6, 1, 1, 1, 'B20240101', 30, NULL, NULL, NULL, 0),
(6, 2, 2, 2, 'B20240102', 80, NULL, NULL, NULL, 0),
(6, 3, 3, 3, 'B20240103', 150, NULL, NULL, NULL, 0),
(6, 4, 4, 4, 'B20240104', 400, NULL, NULL, NULL, 0),
(6, 5, 5, 5, 'B20240105', 250, NULL, NULL, NULL, 0),
(6, 6, 6, 6, 'B20240106', 180, NULL, NULL, NULL, 0),
(6, 7, 7, 7, 'B20240107', 25, NULL, NULL, NULL, 0),
(6, 8, 8, 8, 'B20240108', 15, NULL, NULL, NULL, 0);

-- ==================== 操作日志 ====================
INSERT INTO sys_operation_log (module, operation, method, params, result, operator, ip, duration, create_time) VALUES
('入库管理', '创建入库单', 'InboundController.create', '{"orderNo":"IN202602080001"}', '成功', 'admin', '192.168.1.100', 45, DATE_SUB(NOW(), INTERVAL 29 DAY)),
('入库管理', '审核入库单', 'InboundController.approve', '{"id":1}', '成功', 'admin', '192.168.1.100', 32, DATE_SUB(NOW(), INTERVAL 29 DAY)),
('入库管理', '入库确认', 'InboundController.confirm', '{"id":1}', '成功', 'admin', '192.168.1.100', 128, DATE_SUB(NOW(), INTERVAL 29 DAY)),
('出库管理', '创建出库单', 'OutboundController.create', '{"orderNo":"OUT202602090001"}', '成功', 'admin', '192.168.1.100', 38, DATE_SUB(NOW(), INTERVAL 28 DAY)),
('出库管理', '审核出库单', 'OutboundController.approve', '{"id":1}', '成功', 'admin', '192.168.1.100', 25, DATE_SUB(NOW(), INTERVAL 28 DAY)),
('出库管理', '出库确认', 'OutboundController.confirm', '{"id":1}', '成功', 'admin', '192.168.1.100', 156, DATE_SUB(NOW(), INTERVAL 28 DAY)),
('库存管理', '库存查询', 'InventoryController.list', '{"warehouseId":1}', '成功', 'admin', '192.168.1.100', 15, DATE_SUB(NOW(), INTERVAL 27 DAY)),
('盘点管理', '创建盘点单', 'StockCheckController.create', '{"checkNo":"CK202602150001"}', '成功', 'admin', '192.168.1.100', 52, DATE_SUB(NOW(), INTERVAL 22 DAY)),
('盘点管理', '提交盘点结果', 'StockCheckController.submit', '{"id":1}', '成功', 'admin', '192.168.1.100', 89, DATE_SUB(NOW(), INTERVAL 22 DAY)),
('盘点管理', '审核盘点单', 'StockCheckController.approve', '{"id":1}', '成功', 'admin', '192.168.1.100', 67, DATE_SUB(NOW(), INTERVAL 22 DAY)),
('入库管理', '创建入库单', 'InboundController.create', '{"orderNo":"IN202603050001"}', '成功', 'admin', '192.168.1.100', 41, DATE_SUB(NOW(), INTERVAL 4 DAY)),
('出库管理', '创建出库单', 'OutboundController.create', '{"orderNo":"OUT202603050001"}', '成功', 'operator', '192.168.1.101', 35, DATE_SUB(NOW(), INTERVAL 4 DAY)),
('入库管理', '创建入库单', 'InboundController.create', '{"orderNo":"IN202603080001"}', '成功', 'admin', '192.168.1.100', 39, DATE_SUB(NOW(), INTERVAL 1 DAY)),
('出库管理', '创建出库单', 'OutboundController.create', '{"orderNo":"OUT202603080001"}', '成功', 'admin', '192.168.1.100', 42, DATE_SUB(NOW(), INTERVAL 1 DAY)),
('系统管理', '用户登录', 'AuthController.login', '{"username":"admin"}', '成功', 'admin', '192.168.1.100', 120, NOW()),
('入库管理', '创建入库单', 'InboundController.create', '{"orderNo":"IN202603090001"}', '成功', 'admin', '192.168.1.100', 38, NOW()),
('出库管理', '创建出库单', 'OutboundController.create', '{"orderNo":"OUT202603090001"}', '成功', 'operator', '192.168.1.101', 44, NOW());
