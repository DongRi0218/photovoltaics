package org.example.pvpowersystem2.controller;

import org.example.pvpowersystem2.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查接口（无需鉴权）。
 */
@RestController
public class HealthController {

    /** 健康检查，返回服务状态 */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "up");
        return Result.success(data);
    }


}
