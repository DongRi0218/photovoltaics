package org.example.pvpowersystem2.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.entity.AlarmInfo;
import org.example.pvpowersystem2.mapper.AlarmInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 告警信息管理服务：告警列表、详情、处理。
 */
@Service
public class AlarmService {

    @Autowired
    private AlarmInfoMapper alarmInfoMapper;

    /**
     * 分页查询告警列表（可按状态、电站筛选）。
     */
    public Page<AlarmInfo> listAlarms(long pageNum, long pageSize, Integer status, Long stationId) {
        LambdaQueryWrapper<AlarmInfo> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(AlarmInfo::getStatus, status);
        }
        if (stationId != null) {
            wrapper.eq(AlarmInfo::getStationId, stationId);
        }
        wrapper.orderByDesc(AlarmInfo::getCreateTime);
        return alarmInfoMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 查询告警详情。
     */
    public AlarmInfo getAlarm(Long id) {
        AlarmInfo alarm = alarmInfoMapper.selectById(id);
        if (alarm == null) {
            throw new BusinessException(404, "告警不存在");
        }
        return alarm;
    }

    /**
     * 处理告警（标记为已处理）。
     */
    public void handleAlarm(Long id) {
        AlarmInfo alarm = alarmInfoMapper.selectById(id);
        if (alarm == null) {
            throw new BusinessException(404, "告警不存在");
        }
        AlarmInfo update = new AlarmInfo();
        update.setId(id);
        update.setStatus(1);
        update.setHandleTime(LocalDateTime.now());
        alarmInfoMapper.updateById(update);
    }


}
