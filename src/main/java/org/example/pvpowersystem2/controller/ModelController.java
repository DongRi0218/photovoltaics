package org.example.pvpowersystem2.controller;

import org.example.pvpowersystem2.common.RequireAdmin;
import org.example.pvpowersystem2.common.Result;
import org.example.pvpowersystem2.entity.ModelInfo;
import org.example.pvpowersystem2.service.ModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 模型配置接口：多模型注册、查询、上线/下线（切换）。
 */
@RestController
@RequestMapping("/api/models")
public class ModelController {

    @Autowired
    private ModelService modelService;

    /** 模型列表 */
    @GetMapping
    public Result<List<ModelInfo>> list() {
        return Result.success(modelService.listModels());
    }

    /** 当前在线模型 */
    @GetMapping("/online")
    public Result<ModelInfo> online() {
        return Result.success(modelService.getOnlineModel());
    }

    /** 注册模型（管理员） */
    @RequireAdmin
    @PostMapping
    public Result<Void> add(@RequestBody ModelInfo model) {
        modelService.addModel(model);
        return Result.success();
    }

    /** 修改模型信息（管理员） */
    @RequireAdmin
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ModelInfo model) {
        modelService.updateModel(id, model);
        return Result.success();
    }

    /** 上线模型（切换在线模型，管理员） */
    @RequireAdmin
    @PostMapping("/{id}/online")
    public Result<Void> online(@PathVariable Long id) {
        modelService.onlineModel(id);
        return Result.success();
    }

    /** 下线模型（管理员） */
    @RequireAdmin
    @PostMapping("/{id}/offline")
    public Result<Void> offline(@PathVariable Long id) {
        modelService.offlineModel(id);
        return Result.success();
    }


}
