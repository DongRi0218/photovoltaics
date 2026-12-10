package org.example.pvpowersystem2.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记需要「管理员」权限才能访问的接口。
 *
 * <p>打在 Controller 方法上，由登录拦截器统一校验当前用户角色。</p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAdmin {
}
