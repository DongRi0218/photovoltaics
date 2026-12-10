package org.example.pvpowersystem2;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目启动类
 *
 * <p>基于 Mamba-2 的光伏功率预测与可视化系统 —— 后端服务。
 * 负责：用户与权限、电站管理、历史功率/气象数据管理、预测接口调用、
 * 模型配置、统计分析、异常告警、系统监控。</p>
 */
@SpringBootApplication
// 扫描 Mapper 接口所在包，注册为 MyBatis 的 DAO
@MapperScan("org.example.pvpowersystem2.mapper")
public class PvPowerSystem2Application {

    public static void main(String[] args) {
        SpringApplication.run(PvPowerSystem2Application.class, args);
    }

}
