package org.example.pvpowersystem2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.pvpowersystem2.common.RequireAdmin;
import org.example.pvpowersystem2.common.Result;
import org.example.pvpowersystem2.entity.Station;
import org.example.pvpowersystem2.service.StationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 电站管理接口。
 */
@RestController
@RequestMapping("/api/stations")
public class StationController {

    @Autowired
    private StationService stationService;

    /** 电站列表（分页） */
    @GetMapping
    public Result<Page<Station>> list(@RequestParam(defaultValue = "1") long page,
                                      @RequestParam(defaultValue = "10") long size,
                                      @RequestParam(required = false) String keyword) {
        return Result.success(stationService.listStations(page, size, keyword));
    }

    /** 电站详情 */
    @GetMapping("/{id}")
    public Result<Station> detail(@PathVariable Long id) {
        return Result.success(stationService.getStation(id));
    }

    /** 新增电站（管理员） */
    @RequireAdmin
    @PostMapping
    public Result<Void> add(@RequestBody Station station) {
        stationService.addStation(station);
        return Result.success();
    }

    /** 修改电站（管理员） */
    @RequireAdmin
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Station station) {
        stationService.updateStation(id, station);
        return Result.success();
    }

    /** 删除电站（管理员，逻辑删除） */
    @RequireAdmin
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        stationService.deleteStation(id);
        return Result.success();
    }


}
