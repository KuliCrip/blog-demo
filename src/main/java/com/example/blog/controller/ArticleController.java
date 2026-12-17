package com.example.blog.controller;

import com.example.blog.dto.ArticleCreateRequest;
import com.example.blog.entity.Article;
import com.example.blog.service.ArticleService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @GetMapping("/articles")
    public PageInfo<Article> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return articleService.page(page, size);
    }

    @GetMapping("/articles/{id}")
    public Article detail(@PathVariable("id") Integer id) {
        return articleService.detail(id);
    }

    @GetMapping("/articles/search")
    public List<Article> search(@RequestParam("keyword") String keyword) {
        return articleService.search(keyword);
    }

    @PostMapping("/articles")
    public ResponseEntity<Map<String, Object>> create(
            @RequestBody @Valid ArticleCreateRequest request,
            HttpSession session) {

        Object userId = session.getAttribute("userId");
        if (userId == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 401);
            error.put("message", "请先登录");
            return ResponseEntity.status(401).body(error);
        }

        int rows = articleService.create(request.getTitle(), request.getContent());
        Map<String, Object> result = new HashMap<>();
        result.put("message", "发布成功");
        result.put("affectedRows", rows);
        return ResponseEntity.ok(result);
    }
}