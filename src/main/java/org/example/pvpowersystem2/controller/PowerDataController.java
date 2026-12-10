package org.example.pvpowersystem2.controller;

import org.example.pvpowersystem2.common.RequireAdmin;
import org.example.pvpowersystem2.common.Result;
import org.example.pvpowersystem2.entity.PowerHistory;
import org.example.pvpowersystem2.service.PowerDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 历史发电功率数据接口。
 */
@RestController
@RequestMapping("/api/power")
public class PowerDataController {

    @Autowired
    private PowerDataService powerDataService;

    /** 查询历史功率 */
    @GetMapping("/history")
    public Result<List<PowerHistory>> history(@RequestParam(required = false) Long stationId,
                                              @RequestParam(required = false)
                                              @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                              @RequestParam(required = false)
                                              @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(powerDataService.queryHistory(stationId, startTime, endTime));
    }

    /**
     * 手动导入历史功率（管理员）
     * 请求示例：/api/power/import?stationId=1
     * 请求体：[{"dataTime":"2026-12-04 10:00:00","powerKw":150.0}, ...]
     */
    @RequireAdmin
    @PostMapping("/import")
    public Result<Map<String, Object>> importHistory(@RequestParam Long stationId,
                                                     @RequestBody List<PowerHistory> items) {
        return Result.success(powerDataService.importHistory(stationId, items));
    }


}
