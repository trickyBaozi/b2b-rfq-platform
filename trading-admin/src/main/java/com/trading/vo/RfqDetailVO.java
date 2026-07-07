package com.trading.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RfqDetailVO {
    private Long id;
    private String rfqNo;
    private String title;
    private String buyerCompanyName;
    private String buyerContactName;
    private String buyerContactPhone;
    private Long productId;
    private String productName;
    private String productCode;
    private String specification;
    private BigDecimal quantity;
    private String unit;
    private String pricingMethod;
    private String pricingMethodName;
    private String referenceMarket;
    private String settlementMethod;
    private String settlementMethodName;
    private String paymentMethod;
    private String paymentMethodName;
    private String deliveryProvince;
    private String deliveryCity;
    private String deliveryDistrict;
    private String deliveryAddress;
    private LocalDateTime deliveryDeadline;
    private LocalDateTime validUntil;
    private String description;
    private String status;
    private String statusName;
    private List<RecipientVO> recipients;
    private List<AttachmentVO> attachments;
    private List<QuoteListVO> quotes;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;

    @Data
    public static class RecipientVO {
        private Long supplierId;
        private String supplierCompanyName;
        private Boolean viewed;
        private LocalDateTime viewedTime;
    }

    @Data
    public static class AttachmentVO {
        private Long id;
        private String fileName;
        private Long fileSize;
    }
}
