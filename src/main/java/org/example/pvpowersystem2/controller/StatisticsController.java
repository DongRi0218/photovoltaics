package org.example.pvpowersystem2.controller;

import org.example.pvpowersystem2.common.Result;
import org.example.pvpowersystem2.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 统计分析接口：发电统计、误差分析、准确率。
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /** 日/周/月发电统计概览 */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(@RequestParam Long stationId,
                                                @RequestParam(defaultValue = "day") String period) {
        return Result.success(statisticsService.overview(stationId, period));
    }

    /** 预测误差分析（MAE/RMSE/MAPE） */
    @GetMapping("/error")
    public Result<Map<String, Object>> error(@RequestParam Long stationId) {
        return Result.success(statisticsService.errorAnalysis(stationId));
    }

    /** 预测准确率 */
    @GetMapping("/accuracy")
    public Result<Map<String, Object>> accuracy(@RequestParam Long stationId) {
        return Result.success(statisticsService.accuracy(stationId));
    }


}
