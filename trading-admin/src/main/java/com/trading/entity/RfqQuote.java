package com.trading.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("rfq_quote")
public class RfqQuote {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String quoteNo;
    private String quoteType;
    private Long rfqId;
    private Long supplierId;
    private Long supplierCompanyId;
    private Long buyerId;
    private Long buyerCompanyId;
    private Long productId;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String pricingMethod;
    private BigDecimal premiumDiscount;
    private String referenceMarket;
    private BigDecimal referencePrice;
    private String settlementMethod;
    private String paymentMethod;
    private LocalDateTime deliveryTime;
    private LocalDateTime validUntil;
    private String description;
    private String status;
    private LocalDateTime acceptTime;
    private LocalDateTime rejectTime;
    private String rejectReason;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
