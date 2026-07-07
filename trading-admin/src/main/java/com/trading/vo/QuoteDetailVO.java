package com.trading.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class QuoteDetailVO {
    private Long id;
    private String quoteNo;
    private String quoteType;
    private String quoteTypeName;
    private Long rfqId;
    private String rfqTitle;
    private String supplierCompanyName;
    private String supplierContactName;
    private String supplierContactPhone;
    private String buyerCompanyName;
    private Long productId;
    private String productName;
    private String productCode;
    private String specification;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String pricingMethod;
    private String pricingMethodName;
    private BigDecimal premiumDiscount;
    private String referenceMarket;
    private BigDecimal referencePrice;
    private String settlementMethod;
    private String settlementMethodName;
    private String paymentMethod;
    private String paymentMethodName;
    private LocalDateTime deliveryTime;
    private LocalDateTime validUntil;
    private String description;
    private String status;
    private String statusName;
    private LocalDateTime acceptTime;
    private LocalDateTime rejectTime;
    private String rejectReason;
    private List<RfqDetailVO.AttachmentVO> attachments;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
