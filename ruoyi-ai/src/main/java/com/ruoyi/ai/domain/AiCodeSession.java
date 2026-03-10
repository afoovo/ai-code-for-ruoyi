package com.ruoyi.ai.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * AI 代码生成会话对象
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_ai_code_session")
public class AiCodeSession extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 会话 ID */
    @TableId(type = IdType.AUTO)
    private Long sessionId;

    /** 用户 ID */
    private Long userId;

    /** 会话标题 */
    private String title;

    /** 会话内容（JSON 格式存储对话历史） */
    private String content;

    /** 当前上下文代码快照 */
    private String codeSnapshot;

    /** 使用的项目路径 */
    private String projectPath;

    /** 会话状态：0-活跃 1-归档 */
    private String status;

    /** 最后访问时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastAccessTime;

    /** 关联的生成记录 ID */
    private Long generationId;
}