package com.example.blog.dto;

import javax.validation.constraints.NotBlank;

public class ArticleCreateRequest {

    @NotBlank(message = "文章标题不能为空")
    private String title;

    private String content;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}