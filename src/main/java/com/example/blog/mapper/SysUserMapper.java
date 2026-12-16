package com.example.blog.mapper;

import com.example.blog.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysUserMapper {

    @Select("SELECT * FROM sys_user WHERE username = #{username} AND password = #{password}")
    SysUser findByUsernameAndPassword(@Param("username") String username,
                                      @Param("password") String password);
}