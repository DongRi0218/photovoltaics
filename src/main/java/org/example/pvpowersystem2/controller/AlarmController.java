package org.example.pvpowersystem2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.pvpowersystem2.common.Result;
import org.example.pvpowersystem2.entity.AlarmInfo;
import org.example.pvpowersystem2.service.AlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警信息管理接口。
 */
@RestController
@RequestMapping("/api/alarms")
public class AlarmController {

    @Autowired
    private AlarmService alarmService;

    /** 告警列表（分页，可按状态、电站筛选） */
    @GetMapping
    public Result<Page<AlarmInfo>> list(@RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(required = false) Long stationId) {
        return Result.success(alarmService.listAlarms(page, size, status, stationId));
    }

    /** 告警详情 */
    @GetMapping("/{id}")
    public Result<AlarmInfo> detail(@PathVariable Long id) {
        return Result.success(alarmService.getAlarm(id));
    }

    /** 处理告警（标记为已处理） */
    @PutMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Long id) {
        alarmService.handleAlarm(id);
        return Result.success();
    }


}
