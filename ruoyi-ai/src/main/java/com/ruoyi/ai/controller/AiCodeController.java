package com.ruoyi.ai.controller;

import com.ruoyi.ai.domain.AiCodeGeneration;
import com.ruoyi.ai.domain.AiCodeSession;
import com.ruoyi.ai.service.IAiChatService;
import com.ruoyi.ai.service.IAiCodeGenerationService;
import com.ruoyi.ai.service.IAiCodeSessionService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 代码生成 Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/ai/code")
public class AiCodeController extends BaseController {

    @Autowired
    private IAiCodeSessionService aiCodeSessionService;

    @Autowired
    private IAiCodeGenerationService aiCodeGenerationService;

    @Autowired
    private IAiChatService aiChatService;

    @Value("${ai.enabled:false}")
    private Boolean aiEnabled;

    @Value("${ai.model.name}")
    private String modelName;

    @PreAuthorize("@ss.hasPermi('ai:code:list')")
    @GetMapping("/session/list")
    public TableDataInfo listSession(AiCodeSession aiCodeSession) {
        startPage();
        List<AiCodeSession> list = aiCodeSessionService.selectAiCodeSessionList(aiCodeSession);
        return getDataTable(list);
    }

    @GetMapping("/session/my")
    public AjaxResult getMySessions() {
        Long userId = SecurityUtils.getUserId();
        List<AiCodeSession> list = aiCodeSessionService.selectAiCodeSessionByUserId(userId);
        return AjaxResult.success(list);
    }

    @GetMapping("/session/{sessionId}")
    public AjaxResult getSession(@PathVariable("sessionId") Long sessionId) {
        AiCodeSession session = aiCodeSessionService.getById(sessionId);
        return AjaxResult.success(session);
    }

    @Log(title = "AI代码生成", businessType = BusinessType.INSERT)
    @PostMapping("/session")
    public AjaxResult addSession(@RequestBody AiCodeSession aiCodeSession) {
        aiCodeSession.setUserId(SecurityUtils.getUserId());
        aiCodeSession.setStatus("0");
        aiCodeSession.setLastAccessTime(new Date());
        boolean success = aiCodeSessionService.save(aiCodeSession);
        if (success) {
            return AjaxResult.success(aiCodeSession);
        }
        return AjaxResult.error("创建会话失败");
    }

    @Log(title = "AI代码生成", businessType = BusinessType.UPDATE)
    @PutMapping("/session")
    public AjaxResult editSession(@RequestBody AiCodeSession aiCodeSession) {
        aiCodeSession.setLastAccessTime(new Date());
        return toAjax(aiCodeSessionService.updateById(aiCodeSession) ? 1 : 0);
    }

    @Log(title = "AI代码生成", businessType = BusinessType.DELETE)
    @DeleteMapping("/session/{sessionIds}")
    public AjaxResult removeSession(@PathVariable Long[] sessionIds) {
        return toAjax(aiCodeSessionService.deleteAiCodeSessionByIds(sessionIds));
    }

    @PreAuthorize("@ss.hasPermi('ai:code:list')")
    @GetMapping("/generation/list")
    public TableDataInfo listGeneration(AiCodeGeneration generation) {
        startPage();
        List<AiCodeGeneration> list = aiCodeGenerationService.selectAiCodeGenerationList(generation);
        return getDataTable(list);
    }

    @GetMapping("/generation/session/{sessionId}")
    public AjaxResult getGenerationBySessionId(@PathVariable("sessionId") Long sessionId) {
        List<AiCodeGeneration> list = aiCodeGenerationService.selectAiCodeGenerationBySessionId(sessionId);
        return AjaxResult.success(list);
    }

    @GetMapping("/generation/{generationId}")
    public AjaxResult getGeneration(@PathVariable("generationId") Long generationId) {
        AiCodeGeneration generation = aiCodeGenerationService.getById(generationId);
        return AjaxResult.success(generation);
    }

    @Log(title = "AI代码生成", businessType = BusinessType.OTHER)
    @PostMapping("/chat")
    public AjaxResult chat(@RequestBody Map<String, Object> params) {
        String prompt = (String) params.get("prompt");
        Long sessionId = params.get("sessionId") != null ? Long.valueOf(params.get("sessionId").toString()) : null;
        String codeSnapshot = (String) params.get("codeSnapshot");
        String projectPath = (String) params.get("projectPath");
        Map<String, Object> result = aiChatService.chat(sessionId, prompt, codeSnapshot, projectPath);
        return AjaxResult.success(result);
    }

    @Log(title = "AI代码生成", businessType = BusinessType.UPDATE)
    @PostMapping("/apply")
    public AjaxResult applyCode(@RequestBody Map<String, Object> params) {
        String filePath = (String) params.get("filePath");
        String codeContent = (String) params.get("codeContent");
        if (filePath == null || filePath.isEmpty()) {
            return AjaxResult.error("文件路径不能为空");
        }
        if (codeContent == null || codeContent.isEmpty()) {
            return AjaxResult.error("代码内容不能为空");
        }
        boolean success = aiChatService.applyCode(filePath, codeContent);
        if (success) {
            return AjaxResult.success("代码已成功应用到文件: " + filePath);
        } else {
            return AjaxResult.error("代码应用失败，请检查文件路径和权限");
        }
    }

    @Log(title = "AI代码生成", businessType = BusinessType.OTHER)
    @PostMapping("/analyze")
    public AjaxResult analyzeCode(@RequestBody Map<String, Object> params) {
        String code = (String) params.get("code");
        if (code == null || code.isEmpty()) {
            return AjaxResult.error("代码内容不能为空");
        }
        Map<String, Object> result = aiChatService.analyzeCodeDefects(code);
        return AjaxResult.success(result);
    }

    @Log(title = "AI代码生成", businessType = BusinessType.OTHER)
    @PostMapping("/optimize")
    public AjaxResult optimizeCode(@RequestBody Map<String, Object> params) {
        String code = (String) params.get("code");
        if (code == null || code.isEmpty()) {
            return AjaxResult.error("代码内容不能为空");
        }
        String optimizedCode = aiChatService.optimizeCode(code);
        Map<String, Object> result = new HashMap<>();
        result.put("originalCode", code);
        result.put("optimizedCode", optimizedCode);
        return AjaxResult.success(result);
    }

    @GetMapping("/config")
    public AjaxResult getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("model", modelName);
        config.put("enabled", aiEnabled);
        return AjaxResult.success(config);
    }
}