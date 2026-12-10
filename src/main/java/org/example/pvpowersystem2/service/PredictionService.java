package org.example.pvpowersystem2.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.dto.ModelPredictRequest;
import org.example.pvpowersystem2.dto.ModelPredictResponse;
import org.example.pvpowersystem2.entity.ModelInfo;
import org.example.pvpowersystem2.entity.PowerHistory;
import org.example.pvpowersystem2.entity.PredictionResult;
import org.example.pvpowersystem2.entity.Station;
import org.example.pvpowersystem2.mapper.ModelInfoMapper;
import org.example.pvpowersystem2.mapper.PowerHistoryMapper;
import org.example.pvpowersystem2.mapper.PredictionResultMapper;
import org.example.pvpowersystem2.mapper.StationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 功率预测服务：调用 FastAPI 模型服务完成超短期/短期（日前）预测，并存储结果。
 *
 * <p>预测类型：
 * 超短期 ULTRA_SHORT：未来 4 小时，16 个点（15 分钟间隔）；
 * 短期/日前 SHORT：未来 24 小时，96 个点（15 分钟间隔）。</p>
 */
@Service
public class PredictionService {

    /** 超短期预测（未来 4 小时） */
    public static final String TYPE_ULTRA_SHORT = "ULTRA_SHORT";
    /** 短期/日前预测（未来 24 小时） */
    public static final String TYPE_SHORT = "SHORT";
    /** 采样间隔：15 分钟 */
    public static final int INTERVAL_MINUTES = 15;
    /** 超短期预测点数：16 */
    public static final int ULTRA_SHORT_POINTS = 16;
    /** 短期预测点数：96 */
    public static final int SHORT_POINTS = 96;
    /** 参与预测的历史数据条数 */
    private static final int FEATURE_WINDOW = 96;

    @Autowired
    private PowerHistoryMapper powerHistoryMapper;

    @Autowired
    private PredictionResultMapper predictionResultMapper;

    @Autowired
    private ModelInfoMapper modelInfoMapper;

    @Autowired
    private StationMapper stationMapper;

    @Autowired
    private RestClient restClient;

    /** FastAPI 模型服务地址 */
    @Value("${pv.model.base-url}")
    private String modelBaseUrl;

    /**
     * 执行功率预测。
     *
     * @param stationId   电站ID
     * @param predictType 预测类型：ULTRA_SHORT / SHORT
     * @return 预测结果列表
     */
    public List<PredictionResult> predict(Long stationId, String predictType) {
        // 1. 校验电站
        Station station = stationMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException(404, "电站不存在");
        }

        // 2. 校验预测类型并确定步长
        int horizon;
        if (TYPE_ULTRA_SHORT.equals(predictType)) {
            horizon = ULTRA_SHORT_POINTS;
        } else if (TYPE_SHORT.equals(predictType)) {
            horizon = SHORT_POINTS;
        } else {
            throw new BusinessException("预测类型错误，应为 ULTRA_SHORT 或 SHORT");
        }

        // 3. 查询在线模型
        ModelInfo onlineModel = modelInfoMapper.selectOne(
                new LambdaQueryWrapper<ModelInfo>().eq(ModelInfo::getStatus, 2));
        if (onlineModel == null) {
            throw new BusinessException("无在线模型，请先在模型管理中上线模型");
        }

        // 4. 查询预测时刻之前的历史功率作为特征
        List<PowerHistory> history = powerHistoryMapper.selectList(
                new LambdaQueryWrapper<PowerHistory>()
                        .eq(PowerHistory::getStationId, stationId)
                        .orderByDesc(PowerHistory::getDataTime)
                        .last("limit " + FEATURE_WINDOW));
        if (history.isEmpty()) {
            throw new BusinessException("历史功率数据不足，请先导入历史数据");
        }
        Collections.reverse(history); // 转成时间正序

        // 5. 组装特征，调用 FastAPI 模型服务
        ModelPredictRequest request = new ModelPredictRequest();
        request.setStationId(stationId);
        request.setHorizon(horizon);
        List<Double> historyPower = new ArrayList<>();
        for (PowerHistory h : history) {
            historyPower.add(h.getPowerKw().doubleValue());
        }
        request.setHistoryPower(historyPower);
        request.setWeather(new ArrayList<>());

        ModelPredictResponse response;
        try {
            response = restClient.post()
                    .uri(modelBaseUrl + "/v1/predict")
                    .body(request)
                    .retrieve()
                    .body(ModelPredictResponse.class);
        } catch (Exception e) {
            throw new BusinessException("模型服务调用失败，请检查 FastAPI 服务是否启动：" + e.getMessage());
        }
        if (response == null || response.getPredictions() == null || response.getPredictions().isEmpty()) {
            throw new BusinessException("模型服务返回异常");
        }

        // 6. 生成预测结果并入库
        LocalDateTime predictTime = alignTo15Min(LocalDateTime.now());
        List<PredictionResult> results = new ArrayList<>();
        int pointCount = Math.min(horizon, response.getPredictions().size());
        for (int i = 0; i < pointCount; i++) {
            PredictionResult pr = new PredictionResult();
            pr.setStationId(stationId);
            pr.setPredictType(predictType);
            pr.setPredictTime(predictTime);
            pr.setTargetTime(predictTime.plusMinutes((long) INTERVAL_MINUTES * (i + 1)));
            pr.setPredictPowerKw(BigDecimal.valueOf(response.getPredictions().get(i)));
            pr.setModelVersion(onlineModel.getModelVersion());
            predictionResultMapper.insert(pr);
            results.add(pr);
        }
        return results;
    }

    /**
     * 查询历史预测结果。
     */
    public List<PredictionResult> queryPredictions(Long stationId, String predictType,
                                                   LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<PredictionResult> wrapper = new LambdaQueryWrapper<>();
        if (stationId != null) {
            wrapper.eq(PredictionResult::getStationId, stationId);
        }
        if (predictType != null && !predictType.isBlank()) {
            wrapper.eq(PredictionResult::getPredictType, predictType);
        }
        if (startTime != null) {
            wrapper.ge(PredictionResult::getPredictTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(PredictionResult::getPredictTime, endTime);
        }
        wrapper.orderByAsc(PredictionResult::getPredictTime).orderByAsc(PredictionResult::getTargetTime);
        return predictionResultMapper.selectList(wrapper);
    }

    /**
     * 将时间向下对齐到 15 分钟边界（分钟数为 0/15/30/45）。
     */
    private LocalDateTime alignTo15Min(LocalDateTime t) {
        int minute = t.getMinute();
        int aligned = (minute / 15) * 15;
        return t.withMinute(aligned).withSecond(0).withNano(0);
    }







}
