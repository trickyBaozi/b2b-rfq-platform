package com.trading.enums;

public enum RfqStatus {
    DRAFT("草稿"),
    SENT("已发送"),
    ACCEPTED("已接受"),
    CANCELLED("已取消"),
    EXPIRED("已过期");

    private final String desc;
    RfqStatus(String desc) { this.desc = desc; }
    public String getDesc() { return desc; }
}
