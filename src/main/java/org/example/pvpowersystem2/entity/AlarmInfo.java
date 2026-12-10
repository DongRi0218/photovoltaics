package org.example.pvpowersystem2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 告警信息表实体
 */
@TableName("alarm_info")
public class AlarmInfo {

    /** 告警ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 电站ID（可为空表示系统级告警） */
    private Long stationId;

    /** 告警类型：POWER_ABNORMAL功率异常 DATA_ABNORMAL数据异常 SYSTEM系统异常 */
    private String alarmType;

    /** 级别：1提示 2警告 3严重 */
    private Integer level;

    /** 告警内容 */
    private String content;

    /** 状态：0未处理 1已处理 */
    private Integer status;

    /** 产生时间 */
    private LocalDateTime createTime;

    /** 处理时间 */
    private LocalDateTime handleTime;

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

    public String getAlarmType() {
        return alarmType;
    }

    public void setAlarmType(String alarmType) {
        this.alarmType = alarmType;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(LocalDateTime handleTime) {
        this.handleTime = handleTime;
    }

}
