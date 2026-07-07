package com.trading.enums;

public enum PricingMethod {
    FIXED_PRICE("固定价"),
    PREMIUM_DISCOUNT("升贴水");

    private final String desc;
    PricingMethod(String desc) { this.desc = desc; }
    public String getDesc() { return desc; }
}
