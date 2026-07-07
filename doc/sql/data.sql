-- ============================================================
-- B2B交易平台 - 询报价模块 测试数据
-- 密码均为 123456 的 BCrypt 加密值
-- ============================================================

USE trading_platform;

-- ============================================================
-- 1. 公司数据
-- ============================================================
INSERT INTO company_info (id, company_name, short_name, credit_code, contact_name, contact_phone, contact_email, province, city, district, detail_address) VALUES
(1, '杭州未来贸易有限公司', '未来贸易', '91330100MA00000001', '张三', '13800138001', 'zhangsan@future.com', '浙江省', '杭州市', '余杭区', '仓前街道XX路100号'),
(2, '上海鑫达金属材料有限公司', '鑫达金属', '91310100MA00000002', '李四', '13800138002', 'lisi@xinda.com', '上海市', '上海市', '宝山区', 'XX路200号'),
(3, '宁波东海集团有限公司', '东海集团', '91330200MA00000003', '王五', '13800138003', 'wangwu@donghai.com', '浙江省', '宁波市', '鄞州区', 'XX路300号'),
(4, '江苏长江供应链有限公司', '长江供应链', '91320100MA00000004', '赵六', '13800138004', 'zhaoliu@changjiang.com', '江苏省', '南京市', '建邺区', 'XX路400号'),
(5, '广东珠江实业有限公司', '珠江实业', '91320400MA00000005', '钱七', '13800138005', 'qianqi@zhujiang.com', '广东省', '佛山市', '南海区', 'XX路500号');

-- ============================================================
-- 2. 用户数据
-- ============================================================
INSERT INTO sys_user (id, username, password, real_name, phone, email, user_type, company_id) VALUES
(1, 'buyer001', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三', '13800138001', 'zhangsan@future.com', 'BUYER', 1),
(2, 'buyer002', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '赵六', '13800138004', 'zhaoliu@changjiang.com', 'BUYER', 4),
(3, 'seller001', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四', '13800138002', 'lisi@xinda.com', 'SELLER', 2),
(4, 'seller002', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王五', '13800138003', 'wangwu@donghai.com', 'SELLER', 3),
(5, 'seller003', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '钱七', '13800138005', 'qianqi@zhujiang.com', 'SELLER', 5);

-- ============================================================
-- 3. 商品数据
-- ============================================================
INSERT INTO product_info (id, product_code, product_name, category, specification, unit, brand, origin, description) VALUES
(1, 'ZN-0001', '0#锌锭', '有色金属', 'Zn≥99.995%', '吨', '火炬', '湖南株洲', '标准0#锌锭，符合GB/T 470-2008标准'),
(2, 'AL-0001', 'A00铝锭', '有色金属', 'Al≥99.70%', '吨', '云铝', '云南昆明', '标准A00铝锭，符合GB/T 1196-2017标准'),
(3, 'CU-0001', '1#电解铜', '有色金属', 'Cu≥99.95%', '吨', '江铜', '江西贵溪', '标准1#阴极铜，符合GB/T 467-2010标准'),
(4, 'PB-0001', '1#铅锭', '有色金属', 'Pb≥99.994%', '吨', '豫光', '河南济源', '标准1#铅锭，符合GB/T 469-2013标准'),
(5, 'SN-0001', '1#锡锭', '有色金属', 'Sn≥99.90%', '吨', '云锡', '云南个旧', '标准1#锡锭，符合GB/T 728-2010标准');

-- ============================================================
-- 4. 询价单测试数据
-- ============================================================
INSERT INTO rfq_request (id, rfq_no, title, buyer_id, buyer_company_id, product_id, quantity, unit,
    pricing_method, settlement_method, payment_method, delivery_province, delivery_city, delivery_district,
    delivery_address, delivery_deadline, valid_until, description, status) VALUES
(1, 'RFQ202607050001', '2026年Q3锌锭采购询价', 1, 1, 1, 100.0000, '吨',
    'FIXED_PRICE', 'CASH', 'TT_ADVANCE', '浙江省', '杭州市', '余杭区',
    '余杭区仓前街道XX路100号', '2026-09-30 23:59:59', '2026-07-31 23:59:59', '需提供质检报告，含税含运费', 'SENT'),
(2, 'RFQ202607050002', '铝锭采购', 1, 1, 2, 200.0000, '吨',
    'PREMIUM_DISCOUNT', 'CREDIT_30', 'TT_AGAINST_DOCS', '浙江省', '杭州市', '余杭区',
    '余杭区仓前街道XX路100号', '2026-10-15 23:59:59', '2026-08-15 23:59:59', '升贴水报价，参考上海有色网A00铝均价', 'SENT'),
(3, 'RFQ202607050003', '电解铜急单采购', 1, 1, 3, 50.0000, '吨',
    'FIXED_PRICE', 'CASH', 'TT_ADVANCE', '浙江省', '杭州市', '余杭区',
    '余杭区仓前街道XX路100号', '2026-08-15 23:59:59', '2026-07-10 23:59:59', '急单，要求现货', 'DRAFT');

-- ============================================================
-- 5. 询价收件方测试数据
-- ============================================================
INSERT INTO rfq_request_recipient (id, rfq_id, supplier_id, supplier_company_id, viewed, viewed_time) VALUES
(1, 1, 3, 2, TRUE,  '2026-07-05 14:00:00'),
(2, 1, 4, 3, TRUE,  '2026-07-05 14:30:00'),
(3, 1, 5, 5, FALSE, NULL),
(4, 2, 3, 2, FALSE, NULL),
(5, 2, 5, 5, FALSE, NULL),
(6, 3, 3, 2, FALSE, NULL),
(7, 3, 4, 3, FALSE, NULL);

-- ============================================================
-- 6. 报价单测试数据
-- ============================================================
INSERT INTO rfq_quote (id, quote_no, quote_type, rfq_id, supplier_id, supplier_company_id,
    buyer_id, buyer_company_id, product_id, quantity, unit, unit_price, total_price,
    pricing_method, settlement_method, payment_method, delivery_time, valid_until, description, status) VALUES
(1, 'QT202607050001', 'RFQ_RESPONSE', 1, 3, 2, 1, 1, 1, 100.0000, '吨', 21500.0000, 2150000.0000,
    'FIXED_PRICE', 'CASH', 'TT_AGAINST_DOCS', '2026-09-15 23:59:59', '2026-07-15 23:59:59', '货源充足，可分批交货', 'SENT'),
(2, 'QT202607050002', 'RFQ_RESPONSE', 1, 4, 3, 1, 1, 1, 100.0000, '吨', 21300.0000, 2130000.0000,
    'FIXED_PRICE', 'CREDIT_30', 'TT_AGAINST_DOCS', '2026-09-20 23:59:59', '2026-07-20 23:59:59', '自有矿源，价格优惠', 'SENT'),
(3, 'QT202607050003', 'PROACTIVE', NULL, 5, 5, 1, 1, 4, 200.0000, '吨', 15800.0000, 3160000.0000,
    'FIXED_PRICE', 'CASH', 'TT_ADVANCE', '2026-08-30 23:59:59', '2026-07-25 23:59:59', '现货铅锭，价格从优', 'SENT');
