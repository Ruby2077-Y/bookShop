package com.example.bookshop.common;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {

    // token → userId，放内存里
    private final Map<String, Integer> tokenMap = new ConcurrentHashMap<>();

    // 登录成功时签发
    public String create(Integer userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenMap.put(token, userId);
        return token;
    }

    // 每次请求校验时用
    public Integer getUserId(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return tokenMap.get(token);
    }

    // 退出登录时删除
    public void remove(String token) {
        tokenMap.remove(token);
    }
}