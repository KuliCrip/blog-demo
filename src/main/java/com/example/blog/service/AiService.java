package com.example.blog.service;

import com.example.blog.entity.Article;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    public String summarize(String content) {
        if (content == null || content.trim().isEmpty()) {
            return "文章内容为空，无法生成摘要";
        }
        return callModel(
                "你是一个文章摘要助手，请用简洁的中文概括文章内容，不超过100字。",
                content
        );
    }

    public String answerWithContext(String question, List<Article> articles) {
        if (question == null || question.trim().isEmpty()) {
            return "问题不能为空";
        }

        StringBuilder context = new StringBuilder();
        for (Article a : articles) {
            String content = a.getContent() == null ? "" : a.getContent();
            if (content.length() > 500) {
                content = content.substring(0, 500) + "...";
            }
            context.append("【文章ID:").append(a.getId())
                    .append(" 标题:").append(a.getTitle()).append("】\n")
                    .append(content).append("\n\n");
        }

        String systemPrompt = "你是个人博客助手。请仅根据用户提供的文章资料回答问题；" +
                "如果资料中没有相关信息，请明确回答“根据现有文章没有找到相关内容”，不要编造。";
        String userPrompt = "文章资料：\n" + context + "\n用户问题：" + question;

        return callModel(systemPrompt, userPrompt);
    }

    private String callModel(String systemPrompt, String userPrompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", new Object[]{
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        });

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, requestEntity, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (responseBody == null) {
                throw new RuntimeException("AI 响应为空");
            }

            Object choicesObj = responseBody.get("choices");
            if (!(choicesObj instanceof List) || ((List<?>) choicesObj).isEmpty()) {
                throw new RuntimeException("AI 返回结果无 choices: " + responseBody);
            }

            Map<?, ?> firstChoice = (Map<?, ?>) ((List<?>) choicesObj).get(0);
            Map<?, ?> message = (Map<?, ?>) firstChoice.get("message");
            if (message == null) {
                throw new RuntimeException("AI 返回 message 为空: " + firstChoice);
            }

            Object contentObj = message.get("content");
            return contentObj == null ? "" : contentObj.toString().trim();

        } catch (HttpStatusCodeException e) {
            String errorBody = e.getResponseBodyAsString();
            System.out.println("上游 HTTP 状态码: " + e.getRawStatusCode());
            System.out.println("上游错误内容: " + errorBody);
            throw new RuntimeException("调用大模型失败: " + errorBody, e);
        }
    }
}