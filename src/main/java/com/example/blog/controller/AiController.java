package com.example.blog.controller;

import com.example.blog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AiController {

    @Autowired
    private ArticleService articleService;

    @PostMapping("/ai/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> payload) {
        String question = payload.get("question");
        return articleService.ask(question);
    }
}