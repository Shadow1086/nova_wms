package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.config.AuthInterceptor;
import com.ck.nova.nova_wms.dto.LoginRequest;
import com.ck.nova.nova_wms.service.AuthService;
import com.ck.nova.nova_wms.vo.LoginUserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "01. 认证管理", description = "账号登录、获取当前登录人信息与退出登录")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "账号密码登录", description = "校验 wms_sys_user 账号密码并返回 Bearer Token（无需认证）")
    @SecurityRequirements
    @PostMapping("/login")
    public Result<LoginUserVo> login(@RequestBody LoginRequest request) {
        if (request == null) {
            return Result.fail("请求参数不能为空");
        }
        return Result.ok(authService.login(request.getUsername(), request.getPassword()));
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<LoginUserVo> me() {
        return Result.ok(authService.getCurrentUser());
    }

    @Operation(summary = "退出登录", description = "注销当前会话 Token")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = AuthInterceptor.extractToken(request);
        authService.logout(token);
        return Result.ok();
    }
}
