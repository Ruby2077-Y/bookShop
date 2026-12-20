package com.example.bookshop.service;

import com.example.bookshop.entity.User;

public interface UserService {
    User login(String username, String password);

    void register(String username, String password, String nickname);

    User getProfile(Integer userId);

    void updateProfile(Integer userId, String nickname, String avatar);
}
//这是接口，只声明方法（像C语言）