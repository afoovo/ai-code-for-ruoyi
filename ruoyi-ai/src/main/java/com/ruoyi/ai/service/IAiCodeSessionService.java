package com.ruoyi.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.ai.domain.AiCodeSession;

import java.util.List;

/**
 * AI 代码生成会话 Service 接口
 * 
 * @author ruoyi
 */
public interface IAiCodeSessionService extends IService<AiCodeSession> {

    /**
     * 查询会话列表
     */
    List<AiCodeSession> selectAiCodeSessionList(AiCodeSession aiCodeSession);

    /**
     * 根据用户 ID 查询会话列表
     */
    List<AiCodeSession> selectAiCodeSessionByUserId(Long userId);

    /**
     * 删除会话（批量）
     */
    boolean deleteAiCodeSessionByIds(Long[] sessionIds);
}