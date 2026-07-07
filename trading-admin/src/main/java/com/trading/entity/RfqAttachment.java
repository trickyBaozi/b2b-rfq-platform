package com.trading.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("rfq_attachment")
public class RfqAttachment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String businessType;
    private Long businessId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private Long uploadUserId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime uploadTime;
}
