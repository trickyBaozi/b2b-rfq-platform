package com.trading.enums;

public enum SettlementMethod {
    CASH("现款"),
    CREDIT_30("赊销30天"),
    CREDIT_60("赊销60天"),
    ACCEPTANCE("承兑汇票");

    private final String desc;
    SettlementMethod(String desc) { this.desc = desc; }
    public String getDesc() { return desc; }
}
