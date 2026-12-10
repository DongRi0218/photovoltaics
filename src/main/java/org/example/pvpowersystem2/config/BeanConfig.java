package org.example.pvpowersystem2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.client.RestClient;

/**
 * 通用 Bean 配置：注册密码加密器与 HTTP 客户端。
 */
@Configuration
public class BeanConfig {

    /** 密码加密器（BCrypt），用于密码加密与校验 */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** HTTP 客户端（RestClient，Spring Boot 4 推荐），用于调用 FastAPI 模型服务 */
    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }


}
