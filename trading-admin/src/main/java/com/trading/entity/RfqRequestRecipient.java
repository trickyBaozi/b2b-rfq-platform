package com.trading.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("rfq_request_recipient")
public class RfqRequestRecipient {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long rfqId;
    private Long supplierId;
    private Long supplierCompanyId;
    private Integer viewed;
    private LocalDateTime viewedTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
