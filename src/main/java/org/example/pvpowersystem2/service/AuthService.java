package org.example.pvpowersystem2.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.common.JwtUtil;
import org.example.pvpowersystem2.common.LoginUser;
import org.example.pvpowersystem2.dto.LoginResponse;
import org.example.pvpowersystem2.entity.SysRole;
import org.example.pvpowersystem2.entity.SysUser;
import org.example.pvpowersystem2.entity.SysUserRole;
import org.example.pvpowersystem2.mapper.SysRoleMapper;
import org.example.pvpowersystem2.mapper.SysUserMapper;
import org.example.pvpowersystem2.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证与用户管理服务：登录、用户增删改查。
 */
@Service
public class AuthService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 登录：校验账号密码，生成 token。
     */
    public LoginResponse login(String username, String password) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已停用");
        }

        String role = getUserRole(user.getId());
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), role);
        String token = jwtUtil.generateToken(loginUser);

        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setRole(role);
        return resp;
    }

    /**
     * 查询用户所属角色编码（默认 USER）。
     */
    private String getUserRole(Long userId) {
        SysUserRole ur = sysUserRoleMapper.selectOne(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (ur == null) {
            return "USER";
        }
        SysRole role = sysRoleMapper.selectById(ur.getRoleId());
        return role == null ? "USER" : role.getRoleCode();
    }

    /**
     * 分页查询用户列表（密码字段脱敏）。
     */
    public Page<SysUser> listUsers(long pageNum, long pageSize) {
        Page<SysUser> page = sysUserMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<SysUser>().orderByDesc(SysUser::getId));
        page.getRecords().forEach(u -> u.setPassword(null));
        return page;
    }

    /**
     * 新增用户（密码加密存储），默认角色为普通用户。
     */
    @Transactional
    public void addUser(SysUser user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new BusinessException("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BusinessException("密码不能为空");
        }
        // 用户名唯一性校验
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, user.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        sysUserMapper.insert(user);

        // 默认分配普通用户角色
        SysRole userRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "USER"));
        if (userRole != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(user.getId());
            ur.setRoleId(userRole.getId());
            sysUserRoleMapper.insert(ur);
        }
    }

    /**
     * 修改用户（密码为空则不修改密码）。
     */
    @Transactional
    public void updateUser(Long id, SysUser user) {
        SysUser exist = sysUserMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setId(id);
        user.setUsername(null); // 用户名不允许修改
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null); // 为空则不更新密码
        }
        sysUserMapper.updateById(user);
    }

    /**
     * 删除用户（连同角色关联）。
     */
    @Transactional
    public void deleteUser(Long id) {
        sysUserMapper.deleteById(id);
        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
    }






}
