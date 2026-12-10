package org.example.pvpowersystem2.common;

/**
 * 登录用户上下文：使用 ThreadLocal 保存当前请求的登录用户信息。
 *
 * <p>由登录拦截器在请求进入时设置，请求结束时清理。</p>
 */
public class LoginUserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private LoginUserContext() {
    }

    /** 设置当前登录用户 */
    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    /** 获取当前登录用户 */
    public static LoginUser get() {
        return HOLDER.get();
    }

    /** 清理（防止线程池复用导致信息串扰） */
    public static void clear() {
        HOLDER.remove();
    }


}
