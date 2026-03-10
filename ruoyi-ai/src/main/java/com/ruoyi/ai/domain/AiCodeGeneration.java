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
 * AI 代码生成记录对象
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_ai_code_generation")
public class AiCodeGeneration extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 生成记录 ID */
    @TableId(type = IdType.AUTO)
    private Long generationId;

    /** 会话 ID */
    private Long sessionId;

    /** 用户 ID */
    private Long userId;

    /** 请求内容 */
    private String prompt;

    /** AI 响应内容 */
    private String response;

    /** 生成的代码文件路径 */
    private String filePath;

    /** 生成的代码内容 */
    private String codeContent;

    /** 代码类型：0-新增 1-修改 2-删除 */
    private String codeType;

    /** 执行状态：0-成功 1-失败 */
    private String status;

    /** 错误信息 */
    private String errorMessage;

    /** 执行时间（毫秒） */
    private Long executionTime;

    /** 使用模型 */
    private String modelName;

    /** Token 消耗 */
    private Integer tokenUsage;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}