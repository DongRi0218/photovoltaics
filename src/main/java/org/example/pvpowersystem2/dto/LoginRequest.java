package org.example.pvpowersystem2.dto;


/**
 * 登录请求体
 */
public class LoginRequest {

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
