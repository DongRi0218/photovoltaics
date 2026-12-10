package org.example.pvpowersystem2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 气象数据表实体（15 分钟粒度）
 */
@TableName("weather_data")
public class WeatherData {

    /** 数据ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 电站ID */
    private Long stationId;

    /** 数据时间（15分钟粒度） */
    private LocalDateTime dataTime;

    /** 太阳辐照度（W/m²） */
    private BigDecimal irradiance;

    /** 环境温度（℃） */
    private BigDecimal temperature;

    /** 相对湿度（%） */
    private BigDecimal humidity;

    /** 云量（%） */
    private BigDecimal cloudCover;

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

    public LocalDateTime getDataTime() {
        return dataTime;
    }

    public void setDataTime(LocalDateTime dataTime) {
        this.dataTime = dataTime;
    }

    public BigDecimal getIrradiance() {
        return irradiance;
    }

    public void setIrradiance(BigDecimal irradiance) {
        this.irradiance = irradiance;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public BigDecimal getHumidity() {
        return humidity;
    }

    public void setHumidity(BigDecimal humidity) {
        this.humidity = humidity;
    }

    public BigDecimal getCloudCover() {
        return cloudCover;
    }

    public void setCloudCover(BigDecimal cloudCover) {
        this.cloudCover = cloudCover;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

}
