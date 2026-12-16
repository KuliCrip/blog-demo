package com.example.blog.controller;

import com.example.blog.entity.Article;
import com.example.blog.mapper.ArticleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import com.example.blog.dto.ArticleCreateRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import javax.servlet.http.HttpSession;


@RestController
public class ArticleController {

    @Autowired
    private ArticleMapper articleMapper;

    @GetMapping("/articles")
    public PageInfo<Article> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageHelper.startPage(page, size);
        List<Article> list = articleMapper.findAll();
        return new PageInfo<>(list);
    }

    @GetMapping("/articles/{id}")
    public Article detail(@PathVariable("id") Integer id) {
        articleMapper.increaseViewCount(id);
        return articleMapper.findById(id);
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

        int rows = articleMapper.insert(request.getTitle(), request.getContent());
        Map<String, Object> result = new HashMap<>();
        result.put("message", "发布成功");
        result.put("affectedRows", rows);
        return ResponseEntity.ok(result);
    }

}

