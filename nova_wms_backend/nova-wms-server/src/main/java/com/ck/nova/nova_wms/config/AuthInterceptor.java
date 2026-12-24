package com.ck.nova.nova_wms.config;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.ck.it.constant.ResultCode;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 认证拦截器：支持 Authorization: Bearer &lt;token&gt; 或查询参数 ?token=&lt;token&gt;
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 放行跨域预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = extractToken(request);
        AuthService.TokenSession session = authService.verifyToken(token);
        if (session == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JSONUtil.toJsonStr(
                    Result.fail(ResultCode.UNAUTHORIZED, "未登录或登录已过期，请重新登录")));
            return false;
        }
        AuthContext.set(session.id(), session.username(), session.role(), session.displayName());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }

    public static String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(authHeader)) {
            if (authHeader.startsWith("Bearer ") || authHeader.startsWith("bearer ")) {
                return authHeader.substring(7).trim();
            }
            return authHeader.trim();
        }
        String queryToken = request.getParameter("token");
        return StrUtil.isNotBlank(queryToken) ? queryToken.trim() : null;
    }
}
