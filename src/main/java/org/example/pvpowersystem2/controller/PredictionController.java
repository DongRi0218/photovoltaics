package org.example.pvpowersystem2.controller;

import org.example.pvpowersystem2.common.Result;
import org.example.pvpowersystem2.entity.PredictionResult;
import org.example.pvpowersystem2.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 功率预测接口：超短期（未来4小时）、短期/日前（未来24小时）。
 */
@RestController
@RequestMapping("/api/predictions")
public class PredictionController {

    @Autowired
    private PredictionService predictionService;

    /** 超短期预测（未来 4 小时，16 个点） */
    @PostMapping("/4h")
    public Result<List<PredictionResult>> predict4h(@RequestParam Long stationId) {
        return Result.success(predictionService.predict(stationId, PredictionService.TYPE_ULTRA_SHORT));
    }

    /** 短期/日前预测（未来 24 小时，96 个点） */
    @PostMapping("/24h")
    public Result<List<PredictionResult>> predict24h(@RequestParam Long stationId) {
        return Result.success(predictionService.predict(stationId, PredictionService.TYPE_SHORT));
    }

    /** 查询历史预测结果 */
    @GetMapping
    public Result<List<PredictionResult>> query(@RequestParam(required = false) Long stationId,
                                                @RequestParam(required = false) String predictType,
                                                @RequestParam(required = false)
                                                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                                @RequestParam(required = false)
                                                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(predictionService.queryPredictions(stationId, predictType, startTime, endTime));
    }


}
