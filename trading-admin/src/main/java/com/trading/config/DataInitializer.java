package com.trading.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trading.entity.*;
import com.trading.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 首次启动时自动初始化测试数据
 * 如果数据已存在则跳过，可用于开发环境快速搭建
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final CompanyInfoMapper companyInfoMapper;
    private final ProductInfoMapper productInfoMapper;
    private final RfqRequestMapper rfqRequestMapper;
    private final RfqRequestRecipientMapper recipientMapper;
    private final RfqQuoteMapper quoteMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        try {
            if (sysUserMapper.selectCount(new LambdaQueryWrapper<>()) > 0) {
                log.info("测试数据已存在，跳过初始化");
                return;
            }
        } catch (Exception e) {
            log.warn("数据库表可能不存在，请先执行 doc/sql/schema.sql 创建表结构。跳过测试数据初始化。");
            return;
        }

        log.info("开始初始化测试数据...");

        // Companies
        insertCompany(1L, "杭州未来贸易有限公司", "未来贸易", "91330100MA00000001", "张三", "13800138001", "zhangsan@future.com", "浙江省", "杭州市", "余杭区", "仓前街道XX路100号");
        insertCompany(2L, "上海鑫达金属材料有限公司", "鑫达金属", "91310100MA00000002", "李四", "13800138002", "lisi@xinda.com", "上海市", "上海市", "宝山区", "XX路200号");
        insertCompany(3L, "宁波东海集团有限公司", "东海集团", "91330200MA00000003", "王五", "13800138003", "wangwu@donghai.com", "浙江省", "宁波市", "鄞州区", "XX路300号");
        insertCompany(4L, "江苏长江供应链有限公司", "长江供应链", "91320100MA00000004", "赵六", "13800138004", "zhaoliu@changjiang.com", "江苏省", "南京市", "建邺区", "XX路400号");
        insertCompany(5L, "广东珠江实业有限公司", "珠江实业", "91320400MA00000005", "钱七", "13800138005", "qianqi@zhujiang.com", "广东省", "佛山市", "南海区", "XX路500号");

        // Users - properly hashed passwords
        SysUser u1 = insertUser(1L, "buyer001", "123456", "张三", "13800138001", "zhangsan@future.com", "BUYER", 1L);
        /* SysUser u2 = */ insertUser(2L, "buyer002", "123456", "赵六", "13800138004", "zhaoliu@changjiang.com", "BUYER", 4L);
        SysUser u3 = insertUser(3L, "seller001", "123456", "李四", "13800138002", "lisi@xinda.com", "SELLER", 2L);
        SysUser u4 = insertUser(4L, "seller002", "123456", "王五", "13800138003", "wangwu@donghai.com", "SELLER", 3L);
        SysUser u5 = insertUser(5L, "seller003", "123456", "钱七", "13800138005", "qianqi@zhujiang.com", "SELLER", 5L);

        // Products
        insertProduct(1L, "ZN-0001", "0#锌锭", "有色金属", "Zn≥99.995%", "吨", "火炬", "湖南株洲", "标准0#锌锭，符合GB/T 470-2008标准");
        insertProduct(2L, "AL-0001", "A00铝锭", "有色金属", "Al≥99.70%", "吨", "云铝", "云南昆明", "标准A00铝锭，符合GB/T 1196-2017标准");
        insertProduct(3L, "CU-0001", "1#电解铜", "有色金属", "Cu≥99.95%", "吨", "江铜", "江西贵溪", "标准1#阴极铜，符合GB/T 467-2010标准");
        insertProduct(4L, "PB-0001", "1#铅锭", "有色金属", "Pb≥99.994%", "吨", "豫光", "河南济源", "标准1#铅锭，符合GB/T 469-2013标准");
        insertProduct(5L, "SN-0001", "1#锡锭", "有色金属", "Sn≥99.90%", "吨", "云锡", "云南个旧", "标准1#锡锭，符合GB/T 728-2010标准");

        // RFQ 1
        RfqRequest rfq1 = new RfqRequest();
        rfq1.setId(1L); rfq1.setRfqNo("RFQ202607050001"); rfq1.setTitle("2026年Q3锌锭采购询价");
        rfq1.setBuyerId(u1.getId()); rfq1.setBuyerCompanyId(u1.getCompanyId());
        rfq1.setProductId(1L); rfq1.setQuantity(new BigDecimal("100.0000")); rfq1.setUnit("吨");
        rfq1.setPricingMethod("FIXED_PRICE"); rfq1.setSettlementMethod("CASH"); rfq1.setPaymentMethod("TT_ADVANCE");
        rfq1.setDeliveryProvince("浙江省"); rfq1.setDeliveryCity("杭州市"); rfq1.setDeliveryDistrict("余杭区");
        rfq1.setDeliveryAddress("余杭区仓前街道XX路100号");
        rfq1.setDeliveryDeadline(LocalDateTime.of(2026, 9, 30, 23, 59, 59));
        rfq1.setValidUntil(LocalDateTime.of(2026, 7, 31, 23, 59, 59));
        rfq1.setDescription("需提供质检报告，含税含运费");
        rfq1.setStatus("SENT");
        rfqRequestMapper.insert(rfq1);

        // RFQ 2
        RfqRequest rfq2 = new RfqRequest();
        rfq2.setId(2L); rfq2.setRfqNo("RFQ202607050002"); rfq2.setTitle("铝锭采购");
        rfq2.setBuyerId(u1.getId()); rfq2.setBuyerCompanyId(u1.getCompanyId());
        rfq2.setProductId(2L); rfq2.setQuantity(new BigDecimal("200.0000")); rfq2.setUnit("吨");
        rfq2.setPricingMethod("PREMIUM_DISCOUNT"); rfq2.setReferenceMarket("上海有色网A00铝均价");
        rfq2.setSettlementMethod("CREDIT_30"); rfq2.setPaymentMethod("TT_AGAINST_DOCS");
        rfq2.setDeliveryProvince("浙江省"); rfq2.setDeliveryCity("杭州市"); rfq2.setDeliveryDistrict("余杭区");
        rfq2.setDeliveryAddress("余杭区仓前街道XX路100号");
        rfq2.setDeliveryDeadline(LocalDateTime.of(2026, 10, 15, 23, 59, 59));
        rfq2.setValidUntil(LocalDateTime.of(2026, 8, 15, 23, 59, 59));
        rfq2.setDescription("升贴水报价，参考上海有色网A00铝均价");
        rfq2.setStatus("SENT");
        rfqRequestMapper.insert(rfq2);

        // RFQ 3
        RfqRequest rfq3 = new RfqRequest();
        rfq3.setId(3L); rfq3.setRfqNo("RFQ202607050003"); rfq3.setTitle("电解铜急单采购");
        rfq3.setBuyerId(u1.getId()); rfq3.setBuyerCompanyId(u1.getCompanyId());
        rfq3.setProductId(3L); rfq3.setQuantity(new BigDecimal("50.0000")); rfq3.setUnit("吨");
        rfq3.setPricingMethod("FIXED_PRICE"); rfq3.setSettlementMethod("CASH"); rfq3.setPaymentMethod("TT_ADVANCE");
        rfq3.setDeliveryProvince("浙江省"); rfq3.setDeliveryCity("杭州市"); rfq3.setDeliveryDistrict("余杭区");
        rfq3.setDeliveryAddress("余杭区仓前街道XX路100号");
        rfq3.setDeliveryDeadline(LocalDateTime.of(2026, 8, 15, 23, 59, 59));
        rfq3.setValidUntil(LocalDateTime.of(2026, 7, 10, 23, 59, 59));
        rfq3.setDescription("急单，要求现货");
        rfq3.setStatus("DRAFT");
        rfqRequestMapper.insert(rfq3);

        // Recipients
        insertRecipient(1L, 1L, u3.getId(), u3.getCompanyId(), true, LocalDateTime.of(2026, 7, 5, 14, 0, 0));
        insertRecipient(2L, 1L, u4.getId(), u4.getCompanyId(), true, LocalDateTime.of(2026, 7, 5, 14, 30, 0));
        insertRecipient(3L, 1L, u5.getId(), u5.getCompanyId(), false, null);
        insertRecipient(4L, 2L, u3.getId(), u3.getCompanyId(), false, null);
        insertRecipient(5L, 2L, u5.getId(), u5.getCompanyId(), false, null);
        insertRecipient(6L, 3L, u3.getId(), u3.getCompanyId(), false, null);
        insertRecipient(7L, 3L, u4.getId(), u4.getCompanyId(), false, null);

        // Quotes
        insertQuote(1L, "QT202607050001", "RFQ_RESPONSE", 1L, u3.getId(), 2L, u1.getId(), 1L,
                1L, new BigDecimal("100.0000"), "吨", new BigDecimal("21500.0000"), new BigDecimal("2150000.0000"),
                "FIXED_PRICE", "CASH", "TT_AGAINST_DOCS",
                LocalDateTime.of(2026, 9, 15, 23, 59, 59), LocalDateTime.of(2026, 7, 15, 23, 59, 59),
                "货源充足，可分批交货", "SENT");
        insertQuote(2L, "QT202607050002", "RFQ_RESPONSE", 1L, u4.getId(), 3L, u1.getId(), 1L,
                1L, new BigDecimal("100.0000"), "吨", new BigDecimal("21300.0000"), new BigDecimal("2130000.0000"),
                "FIXED_PRICE", "CREDIT_30", "TT_AGAINST_DOCS",
                LocalDateTime.of(2026, 9, 20, 23, 59, 59), LocalDateTime.of(2026, 7, 20, 23, 59, 59),
                "自有矿源，价格优惠", "SENT");
        insertQuote(3L, "QT202607050003", "PROACTIVE", null, u5.getId(), 5L, u1.getId(), 1L,
                4L, new BigDecimal("200.0000"), "吨", new BigDecimal("15800.0000"), new BigDecimal("3160000.0000"),
                "FIXED_PRICE", "CASH", "TT_ADVANCE",
                LocalDateTime.of(2026, 8, 30, 23, 59, 59), LocalDateTime.of(2026, 7, 25, 23, 59, 59),
                "现货铅锭，价格从优", "SENT");

        log.info("测试数据初始化完成！");
        log.info("可用账号: buyer001/123456 (需求方), seller001/123456 (供应方), seller002/123456 (供应方), seller003/123456 (供应方)");
    }

    private void insertCompany(Long id, String name, String shortName, String creditCode,
                                String contact, String phone, String email,
                                String province, String city, String district, String address) {
        CompanyInfo c = new CompanyInfo();
        c.setId(id); c.setCompanyName(name); c.setShortName(shortName);
        c.setCreditCode(creditCode); c.setContactName(contact);
        c.setContactPhone(phone); c.setContactEmail(email);
        c.setProvince(province); c.setCity(city); c.setDistrict(district);
        c.setDetailAddress(address);
        companyInfoMapper.insert(c);
    }

    private SysUser insertUser(Long id, String username, String password, String realName,
                                String phone, String email, String userType, Long companyId) {
        SysUser u = new SysUser();
        u.setId(id); u.setUsername(username); u.setPassword(passwordEncoder.encode(password));
        u.setRealName(realName); u.setPhone(phone); u.setEmail(email);
        u.setUserType(userType); u.setCompanyId(companyId);
        sysUserMapper.insert(u);
        return u;
    }

    private void insertProduct(Long id, String code, String name, String category,
                                String spec, String unit, String brand, String origin, String desc) {
        ProductInfo p = new ProductInfo();
        p.setId(id); p.setProductCode(code); p.setProductName(name);
        p.setCategory(category); p.setSpecification(spec); p.setUnit(unit);
        p.setBrand(brand); p.setOrigin(origin); p.setDescription(desc);
        productInfoMapper.insert(p);
    }

    private void insertRecipient(Long id, Long rfqId, Long supplierId, Long supplierCompanyId,
                                  boolean viewed, LocalDateTime viewedTime) {
        RfqRequestRecipient r = new RfqRequestRecipient();
        r.setId(id); r.setRfqId(rfqId); r.setSupplierId(supplierId);
        r.setSupplierCompanyId(supplierCompanyId);
        r.setViewed(viewed ? 1 : 0); r.setViewedTime(viewedTime);
        recipientMapper.insert(r);
    }

    private void insertQuote(Long id, String quoteNo, String quoteType, Long rfqId,
                              Long supplierId, Long supplierCompanyId, Long buyerId, Long buyerCompanyId,
                              Long productId, BigDecimal quantity, String unit,
                              BigDecimal unitPrice, BigDecimal totalPrice,
                              String pricingMethod, String settlementMethod, String paymentMethod,
                              LocalDateTime deliveryTime, LocalDateTime validUntil,
                              String description, String status) {
        RfqQuote q = new RfqQuote();
        q.setId(id); q.setQuoteNo(quoteNo); q.setQuoteType(quoteType);
        q.setRfqId(rfqId); q.setSupplierId(supplierId); q.setSupplierCompanyId(supplierCompanyId);
        q.setBuyerId(buyerId); q.setBuyerCompanyId(buyerCompanyId);
        q.setProductId(productId); q.setQuantity(quantity); q.setUnit(unit);
        q.setUnitPrice(unitPrice); q.setTotalPrice(totalPrice);
        q.setPricingMethod(pricingMethod); q.setSettlementMethod(settlementMethod);
        q.setPaymentMethod(paymentMethod);
        q.setDeliveryTime(deliveryTime); q.setValidUntil(validUntil);
        q.setDescription(description); q.setStatus(status);
        quoteMapper.insert(q);
    }
}
