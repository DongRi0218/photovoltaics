package org.example.pvpowersystem2.common;


/**
 * 登录用户信息（JWT token 中携带，拦截器解析后放入上下文）
 */
public class LoginUser {

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 角色编码：USER 普通用户，ADMIN 管理员 */
    private String role;

    /** 是否为管理员 */
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public LoginUser() {
    }

    public LoginUser(Long userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

}
