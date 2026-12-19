package com.example.blog.mapper;

import com.example.blog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;

import java.util.List;

@Mapper
public interface ArticleMapper {

    @Select("SELECT * FROM article ORDER BY created_at DESC")
    List<Article> findAll();

    @Select("SELECT * FROM article WHERE id = #{id}")
    Article findById(@Param("id") Integer id);

    @Select("SELECT * FROM article WHERE title LIKE CONCAT('%', #{keyword}, '%') ORDER BY created_at DESC")
    List<Article> searchByTitle(@Param("keyword") String keyword);

    @Select("SELECT * FROM article WHERE title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR content LIKE CONCAT('%', #{keyword}, '%') " +
            "ORDER BY created_at DESC LIMIT 5")
    List<Article> searchByKeyword(@Param("keyword") String keyword);

    @Insert("INSERT INTO article (title, content) VALUES (#{title}, #{content})")
    int insert(@Param("title") String title, @Param("content") String content);

    @Update("UPDATE article SET view_count = view_count + 1 WHERE id = #{id}")
    int increaseViewCount(@Param("id") Integer id);

    @Update("UPDATE article SET summary = #{summary} WHERE id = #{id}")
    int updateSummary(@Param("id") Integer id, @Param("summary") String summary);

}