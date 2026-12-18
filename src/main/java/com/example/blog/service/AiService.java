package com.example.blog.service;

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

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", new Object[]{
                Map.of("role", "system", "content", "你是一个文章摘要助手，请用简洁的中文概括文章内容，不超过100字。"),
                Map.of("role", "user", "content", content)
        });

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, requestEntity, Map.class);
            Map<String, Object> responseBody = response.getBody();

            System.out.println("AI 原始响应: " + responseBody);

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
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
}