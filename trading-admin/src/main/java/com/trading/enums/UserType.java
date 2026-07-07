package com.trading.enums;

public enum UserType {
    BUYER("需求方"),
    SELLER("供应方");

    private final String desc;

    UserType(String desc) { this.desc = desc; }
    public String getDesc() { return desc; }
}
