package com.trading.security;

import com.trading.entity.SysUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    public static SysUser getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof SysUser) {
            return (SysUser) auth.getPrincipal();
        }
        throw new RuntimeException("用户未登录");
    }

    public static Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public static String getCurrentUserType() {
        return getCurrentUser().getUserType();
    }

    public static Long getCurrentCompanyId() {
        return getCurrentUser().getCompanyId();
    }
}
