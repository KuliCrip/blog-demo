package com.example.blog.service;

import com.example.blog.entity.Article;
import com.example.blog.mapper.ArticleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    public PageInfo<Article> page(Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<Article> list = articleMapper.findAll();
        return new PageInfo<>(list);
    }

    public Article detail(Integer id) {
        articleMapper.increaseViewCount(id);
        return articleMapper.findById(id);
    }

    public int create(String title, String content) {
        return articleMapper.insert(title, content);
    }

    public List<Article> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return articleMapper.searchByTitle(keyword.trim());
    }

}