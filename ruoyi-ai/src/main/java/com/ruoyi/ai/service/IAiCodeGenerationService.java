package com.ruoyi.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.ai.domain.AiCodeGeneration;

import java.util.List;

/**
 * AI 代码生成记录 Service 接口
 * 
 * @author ruoyi
 */
public interface IAiCodeGenerationService extends IService<AiCodeGeneration> {

    /**
     * 查询生成记录列表
     */
    List<AiCodeGeneration> selectAiCodeGenerationList(AiCodeGeneration generation);

    /**
     * 根据会话 ID 查询生成记录
     */
    List<AiCodeGeneration> selectAiCodeGenerationBySessionId(Long sessionId);
}