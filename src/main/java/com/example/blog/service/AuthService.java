package com.example.blog.service;

import com.example.blog.entity.SysUser;
import com.example.blog.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private SysUserMapper sysUserMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SysUser login(String username, String rawPassword) {
        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            return null;
        }
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            return null;
        }
        return user;
    }
}