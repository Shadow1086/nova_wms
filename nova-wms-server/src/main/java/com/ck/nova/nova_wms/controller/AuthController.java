package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.config.AuthInterceptor;
import com.ck.nova.nova_wms.dto.LoginRequest;
import com.ck.nova.nova_wms.service.AuthService;
import com.ck.nova.nova_wms.vo.LoginUserVo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口控制器：登录、查询当前用户、退出登录
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginUserVo> login(@RequestBody LoginRequest request) {
        if (request == null) {
            return Result.fail("请求参数不能为空");
        }
        return Result.ok(authService.login(request.getUsername(), request.getPassword()));
    }

    @GetMapping("/me")
    public Result<LoginUserVo> me() {
        return Result.ok(authService.getCurrentUser());
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = AuthInterceptor.extractToken(request);
        authService.logout(token);
        return Result.ok();
    }
}
