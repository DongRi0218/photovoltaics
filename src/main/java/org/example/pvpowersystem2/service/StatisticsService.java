package org.example.pvpowersystem2.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.entity.PowerHistory;
import org.example.pvpowersystem2.entity.PredictionResult;
import org.example.pvpowersystem2.entity.Station;
import org.example.pvpowersystem2.mapper.PowerHistoryMapper;
import org.example.pvpowersystem2.mapper.PredictionResultMapper;
import org.example.pvpowersystem2.mapper.StationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 统计分析服务：日/周/月发电统计、预测误差分析（MAE/RMSE/MAPE）、准确率计算。
 */
@Service
public class StatisticsService {

    /** 15 分钟 = 0.25 小时，用于由功率计算电量 */
    private static final BigDecimal HOURS_PER_POINT = new BigDecimal("0.25");

    @Autowired
    private PowerHistoryMapper powerHistoryMapper;

    @Autowired
    private PredictionResultMapper predictionResultMapper;

    @Autowired
    private StationMapper stationMapper;

    /**
     * 日/周/月发电统计。
     *
     * @param stationId 电站ID
     * @param period    统计周期：day / week / month
     */
    public Map<String, Object> overview(Long stationId, String period) {
        Station station = stationMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException(404, "电站不存在");
        }

        // 计算统计周期起止时间
        LocalDateTime[] range = calcPeriodRange(period);

        List<PowerHistory> list = powerHistoryMapper.selectList(
                new LambdaQueryWrapper<PowerHistory>()
                        .eq(PowerHistory::getStationId, stationId)
                        .ge(PowerHistory::getDataTime, range[0])
                        .lt(PowerHistory::getDataTime, range[1])
                        .orderByAsc(PowerHistory::getDataTime));

        // 发电量 = 各点功率之和 × 每点时长（0.25 小时）
        BigDecimal totalEnergyKwh = BigDecimal.ZERO;
        BigDecimal powerSum = BigDecimal.ZERO;
        for (PowerHistory h : list) {
            if (h.getPowerKw() != null) {
                powerSum = powerSum.add(h.getPowerKw());
            }
        }
        totalEnergyKwh = powerSum.multiply(HOURS_PER_POINT).setScale(2, RoundingMode.HALF_UP);
        BigDecimal avgPowerKw = list.isEmpty() ? BigDecimal.ZERO
                : powerSum.divide(BigDecimal.valueOf(list.size()), 3, RoundingMode.HALF_UP);

        Map<String, Object> result = new HashMap<>();
        result.put("stationId", stationId);
        result.put("period", period);
        result.put("startTime", range[0]);
        result.put("endTime", range[1]);
        result.put("dataCount", list.size());
        result.put("totalEnergyKwh", totalEnergyKwh);
        result.put("avgPowerKw", avgPowerKw);
        return result;
    }

    /**
     * 预测误差分析：MAE / RMSE / MAPE（基于真实数据计算，不编造）。
     */
    public Map<String, Object> errorAnalysis(Long stationId) {
        List<PredictionResult> predictions = predictionResultMapper.selectList(
                new LambdaQueryWrapper<PredictionResult>().eq(PredictionResult::getStationId, stationId));
        if (predictions.isEmpty()) {
            throw new BusinessException("无预测数据，请先执行预测");
        }

        // 实际功率按 targetTime 对齐
        List<LocalDateTime> times = predictions.stream()
                .map(PredictionResult::getTargetTime).distinct().collect(Collectors.toList());
        List<PowerHistory> actuals = powerHistoryMapper.selectList(
                new LambdaQueryWrapper<PowerHistory>()
                        .eq(PowerHistory::getStationId, stationId)
                        .in(PowerHistory::getDataTime, times));
        Map<LocalDateTime, BigDecimal> actualMap = actuals.stream()
                .collect(Collectors.toMap(PowerHistory::getDataTime, PowerHistory::getPowerKw, (a, b) -> a));

        double sumAbs = 0, sumSq = 0, sumApe = 0;
        int n = 0;
        for (PredictionResult p : predictions) {
            BigDecimal actual = actualMap.get(p.getTargetTime());
            if (actual == null || actual.compareTo(BigDecimal.ZERO) == 0) {
                continue; // 无实际数据或实际为 0 的点跳过
            }
            double pred = p.getPredictPowerKw().doubleValue();
            double act = actual.doubleValue();
            double abs = Math.abs(pred - act);
            sumAbs += abs;
            sumSq += abs * abs;
            sumApe += abs / Math.abs(act);
            n++;
        }
        if (n == 0) {
            throw new BusinessException("无可用于误差分析的实际功率数据");
        }

        double mae = sumAbs / n;
        double rmse = Math.sqrt(sumSq / n);
        double mape = sumApe / n * 100;

        Map<String, Object> result = new HashMap<>();
        result.put("stationId", stationId);
        result.put("mae", round(mae, 4));
        result.put("rmse", round(rmse, 4));
        result.put("mape", round(mape, 4));
        result.put("sampleCount", n);
        return result;
    }

    /**
     * 准确率计算（批注公式加绝对值）：
     * 单点准确率 = [1 - |预测功率 - 实际功率| / 装机容量] × 100%
     */
    public Map<String, Object> accuracy(Long stationId) {
        Station station = stationMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException(404, "电站不存在");
        }
        BigDecimal capacity = station.getCapacityKw();
        if (capacity == null || capacity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("电站装机容量无效，无法计算准确率");
        }

        List<PredictionResult> predictions = predictionResultMapper.selectList(
                new LambdaQueryWrapper<PredictionResult>().eq(PredictionResult::getStationId, stationId));
        if (predictions.isEmpty()) {
            throw new BusinessException("无预测数据，请先执行预测");
        }

        List<LocalDateTime> times = predictions.stream()
                .map(PredictionResult::getTargetTime).distinct().collect(Collectors.toList());
        List<PowerHistory> actuals = powerHistoryMapper.selectList(
                new LambdaQueryWrapper<PowerHistory>()
                        .eq(PowerHistory::getStationId, stationId)
                        .in(PowerHistory::getDataTime, times));
        Map<LocalDateTime, BigDecimal> actualMap = actuals.stream()
                .collect(Collectors.toMap(PowerHistory::getDataTime, PowerHistory::getPowerKw, (a, b) -> a));

        double sumAccuracy = 0;
        int n = 0;
        for (PredictionResult p : predictions) {
            BigDecimal actual = actualMap.get(p.getTargetTime());
            if (actual == null) {
                continue;
            }
            double pred = p.getPredictPowerKw().doubleValue();
            double act = actual.doubleValue();
            double acc = (1 - Math.abs(pred - act) / capacity.doubleValue()) * 100;
            sumAccuracy += acc;
            n++;
        }
        if (n == 0) {
            throw new BusinessException("无可用于准确率计算的实际功率数据");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("stationId", stationId);
        result.put("capacityKw", capacity);
        result.put("avgAccuracy", round(sumAccuracy / n, 2));
        result.put("sampleCount", n);
        return result;
    }

    /**
     * 计算统计周期起止时间。
     */
    private LocalDateTime[] calcPeriodRange(String period) {
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime end;
        switch (period == null ? "day" : period) {
            case "week" -> {
                LocalDate monday = today.with(DayOfWeek.MONDAY);
                start = monday.atStartOfDay();
                end = monday.plusDays(7).atStartOfDay();
            }
            case "month" -> {
                LocalDate first = today.withDayOfMonth(1);
                start = first.atStartOfDay();
                end = first.plusMonths(1).atStartOfDay();
            }
            default -> {
                start = today.atStartOfDay();
                end = today.plusDays(1).atStartOfDay();
            }
        }
        return new LocalDateTime[]{start, end};
    }

    private double round(double value, int scale) {
        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }




}
