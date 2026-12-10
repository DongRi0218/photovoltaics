package org.example.pvpowersystem2.config;

import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.common.JwtUtil;
import org.example.pvpowersystem2.common.LoginUser;
import org.example.pvpowersystem2.common.LoginUserContext;
import org.example.pvpowersystem2.common.RequireAdmin;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录鉴权拦截器：
 * 1. 从请求头 Authorization 中解析 token，还原登录用户；
 * 2. 校验接口是否需要管理员权限（@RequireAdmin 标注的接口）。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 从请求头取 token，支持 "Bearer xxx" 或直接 "xxx"
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 解析 token，失败视为未登录
        LoginUser user = (token == null || token.isEmpty()) ? null : jwtUtil.parseToken(token);
        if (user == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }

        // 保存到上下文，供 Controller / Service 使用
        LoginUserContext.set(user);

        // 校验管理员权限
        if (handler instanceof HandlerMethod) {
            HandlerMethod hm = (HandlerMethod) handler;
            if (hm.getMethodAnnotation(RequireAdmin.class) != null && !user.isAdmin()) {
                throw new BusinessException(403, "无权限，该操作需要管理员权限");
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束，清理 ThreadLocal，防止线程池复用导致信息串扰
        LoginUserContext.clear();
    }


}
