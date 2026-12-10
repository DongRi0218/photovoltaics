package org.example.pvpowersystem2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.pvpowersystem2.common.LoginUser;
import org.example.pvpowersystem2.common.LoginUserContext;
import org.example.pvpowersystem2.common.RequireAdmin;
import org.example.pvpowersystem2.common.Result;
import org.example.pvpowersystem2.dto.LoginRequest;
import org.example.pvpowersystem2.dto.LoginResponse;
import org.example.pvpowersystem2.entity.SysUser;
import org.example.pvpowersystem2.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证与用户管理接口。
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private AuthService authService;

    /** 登录（无需鉴权） */
    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        return Result.success(authService.login(request.getUsername(), request.getPassword()));
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/auth/me")
    public Result<LoginUser> me() {
        return Result.success(LoginUserContext.get());
    }

    /** 用户列表（管理员） */
    @RequireAdmin
    @GetMapping("/users")
    public Result<Page<SysUser>> listUsers(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size) {
        return Result.success(authService.listUsers(page, size));
    }

    /** 新增用户（管理员） */
    @RequireAdmin
    @PostMapping("/users")
    public Result<Void> addUser(@RequestBody SysUser user) {
        authService.addUser(user);
        return Result.success();
    }

    /** 修改用户（管理员） */
    @RequireAdmin
    @PutMapping("/users/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        authService.updateUser(id, user);
        return Result.success();
    }

    /** 删除用户（管理员） */
    @RequireAdmin
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        authService.deleteUser(id);
        return Result.success();
    }


}
