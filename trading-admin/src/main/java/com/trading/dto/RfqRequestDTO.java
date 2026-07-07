package com.trading.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RfqRequestDTO {
    @NotBlank(message = "询价单标题不能为空")
    private String title;

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.0001", message = "数量必须大于0")
    private BigDecimal quantity;

    @NotBlank(message = "单位不能为空")
    private String unit;

    @NotBlank(message = "报价方式不能为空")
    private String pricingMethod;

    private String referenceMarket;
    private String settlementMethod;
    private String paymentMethod;
    private String deliveryProvince;
    private String deliveryCity;
    private String deliveryDistrict;
    private String deliveryAddress;
    private LocalDateTime deliveryDeadline;

    @NotNull(message = "有效期不能为空")
    private LocalDateTime validUntil;

    private String description;

    @NotEmpty(message = "请至少选择一个供应商")
    private List<Long> supplierIds;

    private List<Long> attachmentIds;
}
