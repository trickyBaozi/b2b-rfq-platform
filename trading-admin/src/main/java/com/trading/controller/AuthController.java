package com.trading.controller;

import com.trading.dto.LoginRequest;
import com.trading.dto.RegisterRequest;
import com.trading.entity.SysUser;
import com.trading.security.SecurityUtils;
import com.trading.service.AuthService;
import com.trading.vo.ApiResponse;
import com.trading.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        LoginVO vo = authService.login(request);
        return ApiResponse.success("登录成功", vo);
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.success("注册成功", null);
    }

    @GetMapping("/me")
    public ApiResponse<SysUser> me() {
        SysUser user = authService.getCurrentUser(SecurityUtils.getCurrentUserId());
        user.setPassword(null); // Never expose password
        return ApiResponse.success(user);
    }

    @PostMapping("/refresh")
    public ApiResponse<String> refresh() {
        return ApiResponse.success("Token刷新功能待实现", null);
    }
}
