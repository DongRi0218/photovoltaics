package org.example.pvpowersystem2.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.pvpowersystem2.common.BusinessException;
import org.example.pvpowersystem2.entity.ModelInfo;
import org.example.pvpowersystem2.mapper.ModelInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 模型配置服务：多模型注册、查询、上线/下线（切换）。
 *
 * <p>批注要求：预测模型做成可配置形式，支持多个模型切换。</p>
 */
@Service
public class ModelService {

    /** 状态：训练中 */
    public static final int STATUS_TRAINING = 1;
    /** 状态：在线 */
    public static final int STATUS_ONLINE = 2;
    /** 状态：下线 */
    public static final int STATUS_OFFLINE = 3;

    @Autowired
    private ModelInfoMapper modelInfoMapper;

    /**
     * 查询所有模型。
     */
    public List<ModelInfo> listModels() {
        return modelInfoMapper.selectList(
                new LambdaQueryWrapper<ModelInfo>().orderByDesc(ModelInfo::getId));
    }

    /**
     * 查询当前在线模型。
     */
    public ModelInfo getOnlineModel() {
        return modelInfoMapper.selectOne(
                new LambdaQueryWrapper<ModelInfo>().eq(ModelInfo::getStatus, STATUS_ONLINE));
    }

    /**
     * 注册模型（新增）。
     */
    public void addModel(ModelInfo model) {
        if (model.getModelVersion() == null || model.getModelVersion().isBlank()) {
            throw new BusinessException("模型版本号不能为空");
        }
        Long count = modelInfoMapper.selectCount(
                new LambdaQueryWrapper<ModelInfo>().eq(ModelInfo::getModelVersion, model.getModelVersion()));
        if (count > 0) {
            throw new BusinessException("模型版本号已存在");
        }
        model.setId(null);
        if (model.getStatus() == null) {
            model.setStatus(STATUS_OFFLINE);
        }
        modelInfoMapper.insert(model);
    }

    /**
     * 修改模型信息。
     */
    public void updateModel(Long id, ModelInfo model) {
        ModelInfo exist = modelInfoMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "模型不存在");
        }
        model.setId(id);
        model.setModelVersion(null); // 版本号不允许修改
        modelInfoMapper.updateById(model);
    }

    /**
     * 上线模型（切换在线模型：先下线当前在线模型，再上线目标模型）。
     */
    @Transactional
    public void onlineModel(Long id) {
        ModelInfo model = modelInfoMapper.selectById(id);
        if (model == null) {
            throw new BusinessException(404, "模型不存在");
        }
        // 将当前所有在线模型置为下线
        modelInfoMapper.update(null, new LambdaUpdateWrapper<ModelInfo>()
                .eq(ModelInfo::getStatus, STATUS_ONLINE)
                .set(ModelInfo::getStatus, STATUS_OFFLINE));
        // 上线目标模型
        ModelInfo update = new ModelInfo();
        update.setId(id);
        update.setStatus(STATUS_ONLINE);
        modelInfoMapper.updateById(update);
    }

    /**
     * 下线模型。
     */
    public void offlineModel(Long id) {
        ModelInfo model = modelInfoMapper.selectById(id);
        if (model == null) {
            throw new BusinessException(404, "模型不存在");
        }
        ModelInfo update = new ModelInfo();
        update.setId(id);
        update.setStatus(STATUS_OFFLINE);
        modelInfoMapper.updateById(update);
    }


}
