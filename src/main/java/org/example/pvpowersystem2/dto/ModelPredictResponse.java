package org.example.pvpowersystem2.dto;


import java.util.List;

/**
 * FastAPI 模型服务返回的预测响应体。
 */
public class ModelPredictResponse {

    /** 电站ID */
    private Long stationId;

    /** 预测步长 */
    private Integer horizon;

    /** 预测功率序列（kW） */
    private List<Double> predictions;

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

    public List<Double> getPredictions() {
        return predictions;
    }

    public void setPredictions(List<Double> predictions) {
        this.predictions = predictions;
    }

}
