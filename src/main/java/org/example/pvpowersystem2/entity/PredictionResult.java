package org.example.pvpowersystem2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 预测结果表实体
 */
@TableName("prediction_result")
public class PredictionResult {

    /** 预测ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 电站ID */
    private Long stationId;

    /** 预测类型：ULTRA_SHORT超短期(4h) SHORT短期/日前(24h) */
    private String predictType;

    /** 预测发起时间 */
    private LocalDateTime predictTime;

    /** 预测点对应的目标时间 */
    private LocalDateTime targetTime;

    /** 预测功率（kW） */
    private BigDecimal predictPowerKw;

    /** 产生该预测的模型版本 */
    private String modelVersion;

    /** 入库时间 */
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public String getPredictType() {
        return predictType;
    }

    public void setPredictType(String predictType) {
        this.predictType = predictType;
    }

    public LocalDateTime getPredictTime() {
        return predictTime;
    }

    public void setPredictTime(LocalDateTime predictTime) {
        this.predictTime = predictTime;
    }

    public LocalDateTime getTargetTime() {
        return targetTime;
    }

    public void setTargetTime(LocalDateTime targetTime) {
        this.targetTime = targetTime;
    }

    public BigDecimal getPredictPowerKw() {
        return predictPowerKw;
    }

    public void setPredictPowerKw(BigDecimal predictPowerKw) {
        this.predictPowerKw = predictPowerKw;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

}
