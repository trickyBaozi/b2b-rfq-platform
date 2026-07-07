package com.trading.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RfqListVO {
    private Long id;
    private String rfqNo;
    private String title;
    private String productName;
    private BigDecimal quantity;
    private String unit;
    private String pricingMethod;
    private String pricingMethodName;
    private String status;
    private String statusName;
    private Integer quoteCount;
    private Boolean viewed;
    private LocalDateTime viewedTime;
    private LocalDateTime createdTime;
}
