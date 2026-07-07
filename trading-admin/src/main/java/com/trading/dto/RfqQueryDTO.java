package com.trading.dto;

import lombok.Data;

@Data
public class RfqQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String status;
    private String keyword;
    private String startTime;
    private String endTime;
}
