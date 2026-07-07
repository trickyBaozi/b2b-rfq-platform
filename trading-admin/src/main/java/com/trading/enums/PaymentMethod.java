package com.trading.enums;

public enum PaymentMethod {
    TT_ADVANCE("电汇预付"),
    TT_AGAINST_DOCS("款到交单"),
    LC_SIGHT("即期信用证"),
    LC_90("90天信用证");

    private final String desc;
    PaymentMethod(String desc) { this.desc = desc; }
    public String getDesc() { return desc; }
}
