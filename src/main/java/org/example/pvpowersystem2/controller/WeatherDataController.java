package org.example.pvpowersystem2.controller;

import org.example.pvpowersystem2.common.RequireAdmin;
import org.example.pvpowersystem2.common.Result;
import org.example.pvpowersystem2.entity.WeatherData;
import org.example.pvpowersystem2.service.WeatherDataService;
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
 * 气象数据接口。
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherDataController {

    @Autowired
    private WeatherDataService weatherDataService;

    /** 查询气象数据 */
    @GetMapping
    public Result<List<WeatherData>> query(@RequestParam(required = false) Long stationId,
                                           @RequestParam(required = false)
                                           @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                           @RequestParam(required = false)
                                           @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(weatherDataService.queryWeather(stationId, startTime, endTime));
    }

    /** 手动导入气象数据（管理员） */
    @RequireAdmin
    @PostMapping("/import")
    public Result<Map<String, Object>> importWeather(@RequestParam Long stationId,
                                                     @RequestBody List<WeatherData> items) {
        return Result.success(weatherDataService.importWeather(stationId, items));
    }


}
