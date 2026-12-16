package com.example.blog.controller;

import com.example.blog.dto.LoginRequest;
import com.example.blog.entity.SysUser;
import com.example.blog.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody @Valid LoginRequest request,
                                     HttpSession session) {
        SysUser user = sysUserMapper.findByUsernameAndPassword(
                request.getUsername(), request.getPassword());

        Map<String, Object> result = new HashMap<>();
        if (user == null) {
            result.put("code", 401);
            result.put("message", "用户名或密码错误");
            return result;
        }

        session.setAttribute("userId", user.getId());
        result.put("message", "登录成功");
        result.put("userId", user.getId());
        return result;
    }
}