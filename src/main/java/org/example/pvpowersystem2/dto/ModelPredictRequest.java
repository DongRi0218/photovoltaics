package org.example.pvpowersystem2.dto;


import java.util.List;

/**
 * 发往 FastAPI 模型服务的预测请求体。
 *
 * <p>后端组装历史功率、气象等特征后，调用模型服务完成推理。</p>
 */
public class ModelPredictRequest {

    /** 电站ID */
    private Long stationId;

    /** 预测步长（超短期16，短期/日前96） */
    private Integer horizon;

    /** 历史功率特征序列（kW） */
    private List<Double> historyPower;

    /** 气象特征序列（辐照度等） */
    private List<Double> weather;

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public Integer getHorizon() {
        return horizon;
    }

    public void setHorizon(Integer horizon) {
        this.horizon = horizon;
    }

    public List<Double> getHistoryPower() {
        return historyPower;
    }

    public void setHistoryPower(List<Double> historyPower) {
        this.historyPower = historyPower;
    }

    public List<Double> getWeather() {
        return weather;
    }

    public void setWeather(List<Double> weather) {
        this.weather = weather;
    }

}
