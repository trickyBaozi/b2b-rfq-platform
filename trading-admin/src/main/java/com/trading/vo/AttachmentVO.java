package com.trading.vo;

import lombok.Data;

@Data
public class AttachmentVO {
    private Long id;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
}
