package com.trading.enums;

public enum QuoteType {
    RFQ_RESPONSE("询价响应报价"),
    PROACTIVE("主动报价");

    private final String desc;
    QuoteType(String desc) { this.desc = desc; }
    public String getDesc() { return desc; }
}
