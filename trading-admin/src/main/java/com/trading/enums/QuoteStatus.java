package com.trading.enums;

public enum QuoteStatus {
    DRAFT("草稿"),
    SENT("已发送"),
    ACCEPTED("被接受"),
    REJECTED("被拒绝"),
    EXPIRED("已过期");

    private final String desc;
    QuoteStatus(String desc) { this.desc = desc; }
    public String getDesc() { return desc; }
}
