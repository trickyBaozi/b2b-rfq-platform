package com.trading.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class QuoteListVO {
    private Long id;
    private String quoteNo;
    private String quoteType;
    private String quoteTypeName;
    private Long rfqId;
    private String rfqTitle;
    private String supplierCompanyName;
    private String buyerCompanyName;
    private String productName;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String pricingMethod;
    private String pricingMethodName;
    private String settlementMethod;
    private String settlementMethodName;
    private String paymentMethod;
    private String paymentMethodName;
    private LocalDateTime deliveryTime;
    private LocalDateTime validUntil;
    private String status;
    private String statusName;
    private LocalDateTime createdTime;
}
