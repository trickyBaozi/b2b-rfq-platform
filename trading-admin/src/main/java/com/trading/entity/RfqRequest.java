package com.trading.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("rfq_request")
public class RfqRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String rfqNo;
    private String title;
    private Long buyerId;
    private Long buyerCompanyId;
    private Long productId;
    private BigDecimal quantity;
    private String unit;
    private String pricingMethod;
    private String referenceMarket;
    private String settlementMethod;
    private String paymentMethod;
    private String deliveryProvince;
    private String deliveryCity;
    private String deliveryDistrict;
    private String deliveryAddress;
    private LocalDateTime deliveryDeadline;
    private LocalDateTime validUntil;
    private String description;
    private String cancelReason;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
