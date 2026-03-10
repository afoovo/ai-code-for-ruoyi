package com.ruoyi.ai.service;

import com.ruoyi.ai.domain.AiCodeGeneration;

import java.util.Map;

/**
 * AI 聊天服务接口
 * 
 * @author ruoyi
 */
public interface IAiChatService {

    /**
     * 发送聊天请求
     */
    Map<String, Object> chat(Long sessionId, String prompt, String codeSnapshot, String projectPath);

    /**
     * 应用代码修改
     */
    boolean applyCode(String filePath, String codeContent);

    /**
     * 生成代码
     */
    AiCodeGeneration generateCode(String prompt, String codeType);

    /**
     * 分析代码缺陷
     */
    Map<String, Object> analyzeCodeDefects(String code);

    /**
     * 优化代码
     */
    String optimizeCode(String code);
}