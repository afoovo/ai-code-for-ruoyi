package com.ruoyi.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.ai.domain.AiCodeSession;
import com.ruoyi.ai.mapper.AiCodeSessionMapper;
import com.ruoyi.ai.service.IAiCodeSessionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI 代码生成会话 Service 业务层处理
 * 
 * @author ruoyi
 */
@Service
public class AiCodeSessionServiceImpl extends ServiceImpl<AiCodeSessionMapper, AiCodeSession> implements IAiCodeSessionService {

    @Override
    public List<AiCodeSession> selectAiCodeSessionList(AiCodeSession aiCodeSession) {
        LambdaQueryWrapper<AiCodeSession> wrapper = new LambdaQueryWrapper<>();
        if (aiCodeSession.getUserId() != null) {
            wrapper.eq(AiCodeSession::getUserId, aiCodeSession.getUserId());
        }
        if (aiCodeSession.getTitle() != null && !aiCodeSession.getTitle().isEmpty()) {
            wrapper.like(AiCodeSession::getTitle, aiCodeSession.getTitle());
        }
        if (aiCodeSession.getStatus() != null && !aiCodeSession.getStatus().isEmpty()) {
            wrapper.eq(AiCodeSession::getStatus, aiCodeSession.getStatus());
        }
        wrapper.orderByDesc(AiCodeSession::getLastAccessTime);
        return list(wrapper);
    }

    @Override
    public List<AiCodeSession> selectAiCodeSessionByUserId(Long userId) {
        LambdaQueryWrapper<AiCodeSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiCodeSession::getUserId, userId)
               .eq(AiCodeSession::getStatus, "0")
               .orderByDesc(AiCodeSession::getLastAccessTime);
        return list(wrapper);
    }

    @Override
    public boolean deleteAiCodeSessionByIds(Long[] sessionIds) {
        for (Long sessionId : sessionIds) {
            removeById(sessionId);
        }
        return true;
    }
}