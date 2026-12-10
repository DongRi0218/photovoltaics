package org.example.pvpowersystem2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 模型信息表实体（支持多模型注册与切换）
 */
@TableName("model_info")
public class ModelInfo {

    /** 模型ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 模型版本号 */
    private String modelVersion;

    /** 模型名称 */
    private String modelName;

    /** 状态：1训练中 2在线 3下线 */
    private Integer status;

    /** 训练完成时间 */
    private LocalDateTime trainedAt;

    /** 平均绝对误差 MAE（真实测试数据计算） */
    private BigDecimal mae;

    /** 均方根误差 RMSE（真实测试数据计算） */
    private BigDecimal rmse;

    /** 平均绝对百分比误差 MAPE（真实测试数据计算） */
    private BigDecimal mape;

    /** 模型权重文件路径 */
    private String weightPath;

    /** 模型说明 */
    private String description;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getTrainedAt() {
        return trainedAt;
    }

    public void setTrainedAt(LocalDateTime trainedAt) {
        this.trainedAt = trainedAt;
    }

    public BigDecimal getMae() {
        return mae;
    }

    public void setMae(BigDecimal mae) {
        this.mae = mae;
    }

    public BigDecimal getRmse() {
        return rmse;
    }

    public void setRmse(BigDecimal rmse) {
        this.rmse = rmse;
    }

    public BigDecimal getMape() {
        return mape;
    }

    public void setMape(BigDecimal mape) {
        this.mape = mape;
    }

    public String getWeightPath() {
        return weightPath;
    }

    public void setWeightPath(String weightPath) {
        this.weightPath = weightPath;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

}
