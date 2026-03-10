package com.ruoyi.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.ai.domain.AiCodeGeneration;
import com.ruoyi.ai.mapper.AiCodeGenerationMapper;
import com.ruoyi.ai.service.IAiCodeGenerationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI 代码生成记录 Service 业务层处理
 * 
 * @author ruoyi
 */
@Service
public class AiCodeGenerationServiceImpl extends ServiceImpl<AiCodeGenerationMapper, AiCodeGeneration> implements IAiCodeGenerationService {

    @Override
    public List<AiCodeGeneration> selectAiCodeGenerationList(AiCodeGeneration generation) {
        LambdaQueryWrapper<AiCodeGeneration> wrapper = new LambdaQueryWrapper<>();
        if (generation.getSessionId() != null) {
            wrapper.eq(AiCodeGeneration::getSessionId, generation.getSessionId());
        }
        if (generation.getUserId() != null) {
            wrapper.eq(AiCodeGeneration::getUserId, generation.getUserId());
        }
        if (generation.getCodeType() != null && !generation.getCodeType().isEmpty()) {
            wrapper.eq(AiCodeGeneration::getCodeType, generation.getCodeType());
        }
        if (generation.getStatus() != null && !generation.getStatus().isEmpty()) {
            wrapper.eq(AiCodeGeneration::getStatus, generation.getStatus());
        }
        if (generation.getModelName() != null && !generation.getModelName().isEmpty()) {
            wrapper.like(AiCodeGeneration::getModelName, generation.getModelName());
        }
        wrapper.orderByDesc(AiCodeGeneration::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<AiCodeGeneration> selectAiCodeGenerationBySessionId(Long sessionId) {
        LambdaQueryWrapper<AiCodeGeneration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiCodeGeneration::getSessionId, sessionId)
               .orderByAsc(AiCodeGeneration::getCreateTime);
        return list(wrapper);
    }
}