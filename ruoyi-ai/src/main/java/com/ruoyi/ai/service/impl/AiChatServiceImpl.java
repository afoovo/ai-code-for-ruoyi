package com.ruoyi.ai.service.impl;

import com.ruoyi.ai.domain.AiCodeGeneration;
import com.ruoyi.ai.service.IAiChatService;
import com.ruoyi.ai.service.IAiCodeGenerationService;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * AI 聊天服务实现类
 * 
 * @author ruoyi
 */
@Service
public class AiChatServiceImpl implements IAiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatServiceImpl.class);

    @Autowired
    private IAiCodeGenerationService aiCodeGenerationService;

    @Value("${ai.model.name}")
    private String modelName;

    @Value("${ai.model.api-key}")
    private String apiKey;

    @Value("${ai.model.api-url}")
    private String apiUrl;

    @Value("${ai.enabled}")
    private Boolean aiEnabled;

    @Value("${ai.model.timeout:300000}")
    private int aiTimeout;

    private RestTemplate restTemplate;

    public void init() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000); // 连接超时30秒
        factory.setReadTimeout(aiTimeout);   // 读取超时使用配置值（大模型生成需要较长时间）
        this.restTemplate = new RestTemplate(factory);
    }

    private RestTemplate getRestTemplate() {
        if (restTemplate == null) {
            init();
        }
        return restTemplate;
    }

    @Override
    public Map<String, Object> chat(Long sessionId, String prompt, String codeSnapshot, String projectPath) {
        Map<String, Object> result = new HashMap<>();
        long startTime = System.currentTimeMillis();

        AiCodeGeneration generation = new AiCodeGeneration();
        generation.setSessionId(sessionId);
        generation.setUserId(SecurityUtils.getUserId());
        generation.setPrompt(prompt);
        generation.setModelName(modelName);

        try {
            String response;
            String codeContent = "";
            String filePath = "";

            if (aiEnabled && StringUtils.isNotEmpty(apiUrl)) {
                response = callAiApi(prompt, codeSnapshot);
                Map<String, String> parsed = parseCodeFromResponse(response);
                codeContent = parsed.get("code");
                filePath = parsed.get("filePath");
            } else {
                response = generateMockResponse(prompt);
                codeContent = generateMockCode(prompt);
                filePath = suggestFilePath(prompt);
            }

            generation.setResponse(response);
            generation.setCodeContent(codeContent);
            generation.setFilePath(filePath);
            generation.setCodeType("0");
            generation.setStatus("0");
            generation.setExecutionTime(System.currentTimeMillis() - startTime);
            generation.setTokenUsage(estimateTokens(prompt, response));

            result.put("response", response);
            result.put("codeContent", codeContent);
            result.put("filePath", filePath);

        } catch (Exception e) {
            log.error("AI 聊天请求失败", e);
            generation.setStatus("1");
            generation.setErrorMessage(e.getMessage());
            result.put("response", "请求失败: " + e.getMessage());
            result.put("codeContent", "");
            result.put("filePath", "");
        }

        aiCodeGenerationService.save(generation);
        return result;
    }

    @Override
    public boolean applyCode(String filePath, String codeContent) {
        try {
            String fullPath = getFullPath(filePath);
            Path path = Paths.get(fullPath);
            Files.createDirectories(path.getParent());
            try (FileWriter writer = new FileWriter(fullPath)) {
                writer.write(codeContent);
            }
            log.info("代码已应用到文件: {}", fullPath);
            return true;
        } catch (Exception e) {
            log.error("应用代码失败", e);
            return false;
        }
    }

    @Override
    public AiCodeGeneration generateCode(String prompt, String codeType) {
        Map<String, Object> result = chat(null, prompt, null, null);
        AiCodeGeneration generation = new AiCodeGeneration();
        generation.setPrompt(prompt);
        generation.setResponse((String) result.get("response"));
        generation.setCodeContent((String) result.get("codeContent"));
        generation.setFilePath((String) result.get("filePath"));
        generation.setCodeType(codeType);
        generation.setStatus("0");
        return generation;
    }

    @Override
    public Map<String, Object> analyzeCodeDefects(String code) {
        String prompt = "请分析以下代码的潜在缺陷和问题，并提供修复建议：\n\n```\n" + code + "\n```";
        Map<String, Object> result = chat(null, prompt, code, null);
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("defects", result.get("response"));
        analysis.put("suggestions", "请根据 AI 分析结果进行修复");
        return analysis;
    }

    @Override
    public String optimizeCode(String code) {
        String prompt = "请优化以下代码的性能和可读性，保持功能不变：\n\n```\n" + code + "\n```";
        Map<String, Object> result = chat(null, prompt, code, null);
        return (String) result.get("codeContent");
    }

    private String callAiApi(String prompt, String context) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 判断是否为 Ollama 服务（无 API Key 且 URL 包含 11434 端口）
            boolean isOllama = StringUtils.isEmpty(apiKey) && apiUrl != null && apiUrl.contains("11434");
            
            String fullPrompt = getSystemPrompt() + "\n\n";
            if (StringUtils.isNotEmpty(context)) {
                fullPrompt += "当前代码上下文：\n```\n" + context + "\n```\n\n";
            }
            fullPrompt += "用户请求：" + prompt;

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);
            requestBody.put("prompt", fullPrompt);
            requestBody.put("stream", false);

            // Ollama API 端点
            String endpoint = apiUrl;
            if (!endpoint.endsWith("/api/generate") && !endpoint.endsWith("/api/generate/")) {
                if (endpoint.endsWith("/")) {
                    endpoint = endpoint + "api/generate";
                } else {
                    endpoint = endpoint + "/api/generate";
                }
            }

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = getRestTemplate().exchange(endpoint, HttpMethod.POST, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                // Ollama 返回格式
                if (body.containsKey("response")) {
                    return (String) body.get("response");
                }
                // OpenAI 兼容格式
                List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) choice.get("message");
                    return message.get("content");
                }
            }
            return "AI 响应异常，请稍后重试";
        } catch (Exception e) {
            log.error("调用 AI API 失败", e);
            return "AI 服务暂时不可用: " + e.getMessage();
        }
    }

    private String getSystemPrompt() {
        return "你是一个专业的代码助手，擅长 Java、Spring Boot、Vue.js 等ruoyi技术栈。" +
                "你的任务是帮助用户生成、修改、优化代码，以及修复代码缺陷。" +
                "在生成代码时，请遵循最佳实践和代码规范，添加必要的注释。" +
                "如果需要生成文件，请在响应中包含文件路径注释，格式为：// filepath: /path/to/file.java";
    }

    private Map<String, String> parseCodeFromResponse(String response) {
        Map<String, String> result = new HashMap<>();
        result.put("code", "");
        result.put("filePath", "");
        if (StringUtils.isEmpty(response)) return result;

        int codeStart = response.indexOf("```");
        if (codeStart != -1) {
            int langEnd = response.indexOf("\n", codeStart);
            int codeEnd = response.indexOf("```", langEnd + 1);
            if (codeEnd != -1) {
                result.put("code", response.substring(langEnd + 1, codeEnd).trim());
            }
        }

        int filepathIndex = response.indexOf("// filepath:");
        if (filepathIndex != -1) {
            int lineEnd = response.indexOf("\n", filepathIndex);
            if (lineEnd != -1) {
                result.put("filePath", response.substring(filepathIndex + 11, lineEnd).trim());
            }
        }
        return result;
    }

    private String generateMockResponse(String prompt) {
        return "我已收到您的请求：" + prompt + "\n\n由于 AI 服务尚未配置，这是一个模拟响应。\n" +
                "请在 application.yml 中配置 AI 参数以启用 AI 功能。";
    }

    private String generateMockCode(String prompt) {
        return "// 示例配置 - 请配置 AI 服务以生成真实代码\n" +
                "# AI 代码生成配置\n" +
                "ai:\n" +
                "  # 是否启用 AI 功能\n" +
                "  enabled: true\n" +
                "  model:\n" +
                "    name: qwen3.5:122b-a10b-q4_K_M\n" +
                "    # API Key (请配置您自己的 API Key)\n" +
                "    api-key: \n" +
                "    # API 地址 (OpenAI 兼容的 API 地址)\n" +
                "    api-url: http://192.168.110.35:11434/";
    }

    private String suggestFilePath(String prompt) {
        return "src/main/java/com/ruoyi/generated/Generated" + System.currentTimeMillis() + ".java";
    }

    private String getFullPath(String filePath) {
        if (filePath.startsWith("/")) return filePath;
        return RuoYiConfig.getProfile() + "/" + filePath;
    }

    private Integer estimateTokens(String prompt, String response) {
        int promptTokens = prompt != null ? prompt.length() / 4 : 0;
        int responseTokens = response != null ? response.length() / 4 : 0;
        return promptTokens + responseTokens;
    }
}