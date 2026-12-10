package org.example.pvpowersystem2.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.pvpowersystem2.entity.SysRole;
import org.example.pvpowersystem2.entity.SysUser;
import org.example.pvpowersystem2.entity.SysUserRole;
import org.example.pvpowersystem2.mapper.SysRoleMapper;
import org.example.pvpowersystem2.mapper.SysUserMapper;
import org.example.pvpowersystem2.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器：应用启动时，若用户表为空，自动创建默认管理员账号。
 *
 * <p>默认管理员：用户名 admin，密码 123456（角色 ADMIN）。
 * 说明：角色表数据由 sql/init.sql 初始化。</p>
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    public void run(String... args) {
        // 用户表已有数据则跳过
        if (sysUserMapper.selectCount(null) > 0) {
            return;
        }

        // 1. 创建管理员用户（密码 BCrypt 加密）
        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPassword(new BCryptPasswordEncoder().encode("123456"));
        admin.setRealName("系统管理员");
        admin.setStatus(1);
        sysUserMapper.insert(admin);

        // 2. 查询管理员角色，建立用户-角色关联
        SysRole adminRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "ADMIN"));
        if (adminRole != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(admin.getId());
            ur.setRoleId(adminRole.getId());
            sysUserRoleMapper.insert(ur);
        }

        log.info("已初始化默认管理员账号：admin / 123456");
    }

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);




}
