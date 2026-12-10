package org.example.pvpowersystem2.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.entity.Station;
import org.example.pvpowersystem2.entity.WeatherData;
import org.example.pvpowersystem2.mapper.StationMapper;
import org.example.pvpowersystem2.mapper.WeatherDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 气象数据服务：查询、手动导入（15 分钟降采样 + 去重）。
 */
@Service
public class WeatherDataService {

    @Autowired
    private WeatherDataMapper weatherDataMapper;

    @Autowired
    private StationMapper stationMapper;

    /**
     * 查询气象数据（按电站 + 时间范围）。
     */
    public List<WeatherData> queryWeather(Long stationId, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<WeatherData> wrapper = new LambdaQueryWrapper<>();
        if (stationId != null) {
            wrapper.eq(WeatherData::getStationId, stationId);
        }
        if (startTime != null) {
            wrapper.ge(WeatherData::getDataTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(WeatherData::getDataTime, endTime);
        }
        wrapper.orderByAsc(WeatherData::getDataTime);
        return weatherDataMapper.selectList(wrapper);
    }

    /**
     * 手动导入气象数据（15 分钟降采样 + 去重）。
     */
    public Map<String, Object> importWeather(Long stationId, List<WeatherData> items) {
        if (stationId == null) {
            throw new BusinessException("电站ID不能为空");
        }
        Station station = stationMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException(404, "电站不存在");
        }

        int imported = 0;
        int skippedBySampling = 0;
        int skippedByDuplicate = 0;

        for (WeatherData item : items) {
            LocalDateTime t = item.getDataTime();
            if (t == null) {
                skippedBySampling++;
                continue;
            }
            // 降采样：只保留分钟数为 0/15/30/45 的数据
            if (t.getMinute() % 15 != 0) {
                skippedBySampling++;
                continue;
            }
            // 去重
            Long count = weatherDataMapper.selectCount(new LambdaQueryWrapper<WeatherData>()
                    .eq(WeatherData::getStationId, stationId)
                    .eq(WeatherData::getDataTime, t));
            if (count > 0) {
                skippedByDuplicate++;
                continue;
            }
            WeatherData wd = new WeatherData();
            wd.setStationId(stationId);
            wd.setDataTime(t);
            wd.setIrradiance(item.getIrradiance());
            wd.setTemperature(item.getTemperature());
            wd.setHumidity(item.getHumidity());
            wd.setCloudCover(item.getCloudCover());
            weatherDataMapper.insert(wd);
            imported++;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("imported", imported);
        result.put("skippedBySampling", skippedBySampling);
        result.put("skippedByDuplicate", skippedByDuplicate);
        return result;
    }



}
