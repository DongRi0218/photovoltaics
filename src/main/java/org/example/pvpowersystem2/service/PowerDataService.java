package org.example.pvpowersystem2.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.entity.AlarmInfo;
import org.example.pvpowersystem2.entity.PowerHistory;
import org.example.pvpowersystem2.entity.Station;
import org.example.pvpowersystem2.mapper.AlarmInfoMapper;
import org.example.pvpowersystem2.mapper.PowerHistoryMapper;
import org.example.pvpowersystem2.mapper.StationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 历史发电功率数据服务：查询、手动导入（含 15 分钟降采样、异常检测、去重）。
 */
@Service
public class PowerDataService {

    @Autowired
    private PowerHistoryMapper powerHistoryMapper;

    @Autowired
    private StationMapper stationMapper;

    @Autowired
    private AlarmInfoMapper alarmInfoMapper;

    /**
     * 查询历史功率（按电站 + 时间范围）。
     */
    public List<PowerHistory> queryHistory(Long stationId, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<PowerHistory> wrapper = new LambdaQueryWrapper<>();
        if (stationId != null) {
            wrapper.eq(PowerHistory::getStationId, stationId);
        }
        if (startTime != null) {
            wrapper.ge(PowerHistory::getDataTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(PowerHistory::getDataTime, endTime);
        }
        wrapper.orderByAsc(PowerHistory::getDataTime);
        return powerHistoryMapper.selectList(wrapper);
    }

    /**
     * 手动导入历史功率数据（批注要求：保留手动导入接口，暂不接传感器实时接入）。
     *
     * <p>处理逻辑：
     * 1. 降采样到 15 分钟，只保留分钟数为 0/15/30/45 的数据点；
     * 2. 异常检测：负功率、超出装机容量的数据不导入并产生告警；
     * 3. 去重：同一电站同一时间点只保留一条。</p>
     *
     * @return 导入统计：imported 成功导入、skippedBySampling 采样过滤、skippedByAbnormal 异常过滤、skippedByDuplicate 重复过滤
     */
    public Map<String, Object> importHistory(Long stationId, List<PowerHistory> items) {
        if (stationId == null) {
            throw new BusinessException("电站ID不能为空");
        }
        Station station = stationMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException(404, "电站不存在");
        }

        int imported = 0;
        int skippedBySampling = 0;
        int skippedByAbnormal = 0;
        int skippedByDuplicate = 0;

        for (PowerHistory item : items) {
            LocalDateTime t = item.getDataTime();
            if (t == null) {
                skippedBySampling++;
                continue;
            }

            // 1. 降采样：只保留分钟数为 0/15/30/45 的数据
            if (t.getMinute() % 15 != 0) {
                skippedBySampling++;
                continue;
            }

            BigDecimal power = item.getPowerKw();
            if (power == null) {
                skippedByAbnormal++;
                continue;
            }

            // 2. 异常检测：负功率
            if (power.compareTo(BigDecimal.ZERO) < 0) {
                addAlarm(stationId, "DATA_ABNORMAL", 2,
                        "检测到负功率数据：" + power + " kW（时间 " + t + "）");
                skippedByAbnormal++;
                continue;
            }
            // 异常检测：超出装机容量
            if (power.compareTo(station.getCapacityKw()) > 0) {
                addAlarm(stationId, "POWER_ABNORMAL", 2,
                        "功率 " + power + " kW 超出装机容量 " + station.getCapacityKw() + " kW（时间 " + t + "）");
                skippedByAbnormal++;
                continue;
            }

            // 3. 去重
            Long count = powerHistoryMapper.selectCount(new LambdaQueryWrapper<PowerHistory>()
                    .eq(PowerHistory::getStationId, stationId)
                    .eq(PowerHistory::getDataTime, t));
            if (count > 0) {
                skippedByDuplicate++;
                continue;
            }

            // 4. 入库
            PowerHistory ph = new PowerHistory();
            ph.setStationId(stationId);
            ph.setDataTime(t);
            ph.setPowerKw(power);
            powerHistoryMapper.insert(ph);
            imported++;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("imported", imported);
        result.put("skippedBySampling", skippedBySampling);
        result.put("skippedByAbnormal", skippedByAbnormal);
        result.put("skippedByDuplicate", skippedByDuplicate);
        return result;
    }

    /**
     * 产生告警。
     */
    private void addAlarm(Long stationId, String alarmType, Integer level, String content) {
        AlarmInfo alarm = new AlarmInfo();
        alarm.setStationId(stationId);
        alarm.setAlarmType(alarmType);
        alarm.setLevel(level);
        alarm.setContent(content);
        alarm.setStatus(0);
        alarmInfoMapper.insert(alarm);
    }




}
