package org.example.pvpowersystem2.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.entity.Station;
import org.example.pvpowersystem2.mapper.StationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 电站管理服务：电站增删改查（支持多个电站）。
 */
@Service
public class StationService {

    @Autowired
    private StationMapper stationMapper;

    /**
     * 分页查询电站列表（可按名称模糊搜索）。
     */
    public Page<Station> listStations(long pageNum, long pageSize, String keyword) {
        LambdaQueryWrapper<Station> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Station::getStationName, keyword);
        }
        wrapper.orderByDesc(Station::getId);
        return stationMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 查询电站详情。
     */
    public Station getStation(Long id) {
        Station station = stationMapper.selectById(id);
        if (station == null) {
            throw new BusinessException(404, "电站不存在");
        }
        return station;
    }

    /**
     * 新增电站。
     */
    public void addStation(Station station) {
        if (station.getStationName() == null || station.getStationName().isBlank()) {
            throw new BusinessException("电站名称不能为空");
        }
        if (station.getCapacityKw() == null || station.getCapacityKw().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("装机容量必须大于 0");
        }
        Long count = stationMapper.selectCount(
                new LambdaQueryWrapper<Station>().eq(Station::getStationName, station.getStationName()));
        if (count > 0) {
            throw new BusinessException("电站名称已存在");
        }
        station.setId(null);
        if (station.getStatus() == null) {
            station.setStatus(1);
        }
        stationMapper.insert(station);
    }

    /**
     * 修改电站。
     */
    public void updateStation(Long id, Station station) {
        Station exist = stationMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "电站不存在");
        }
        station.setId(id);
        station.setStationName(null); // 名称不允许修改
        stationMapper.updateById(station);
    }

    /**
     * 删除电站（逻辑删除：状态置为停用）。
     */
    public void deleteStation(Long id) {
        Station exist = stationMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "电站不存在");
        }
        Station update = new Station();
        update.setId(id);
        update.setStatus(0);
        stationMapper.updateById(update);
    }


}
