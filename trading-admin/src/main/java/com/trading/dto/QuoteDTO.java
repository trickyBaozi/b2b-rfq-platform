package com.trading.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class QuoteDTO {
    private Long rfqId;

    private Long buyerId;

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.0001", message = "数量必须大于0")
    private BigDecimal quantity;

    @NotBlank(message = "单位不能为空")
    private String unit;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.0001", message = "单价必须大于0")
    private BigDecimal unitPrice;

    @NotBlank(message = "报价方式不能为空")
    private String pricingMethod;

    private BigDecimal premiumDiscount;
    private String referenceMarket;
    private BigDecimal referencePrice;
    private String settlementMethod;
    private String paymentMethod;
    private LocalDateTime deliveryTime;

    @NotNull(message = "有效期不能为空")
    private LocalDateTime validUntil;

    private String description;
    private List<Long> attachmentIds;
}
