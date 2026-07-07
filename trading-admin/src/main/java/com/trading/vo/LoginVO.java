package com.trading.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginVO {
    private String token;
    private String tokenType;
    private long expiresIn;
    private UserInfoVO userInfo;

    @Data
    @Builder
    public static class UserInfoVO {
        private Long id;
        private String username;
        private String realName;
        private String userType;
        private Long companyId;
        private String companyName;
    }
}
