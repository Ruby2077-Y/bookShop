package com.example.bookshop.service.impl;

import com.example.bookshop.entity.User;
import com.example.bookshop.mapper.UserMapper;
import com.example.bookshop.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;//密码
import org.springframework.security.crypto.password.PasswordEncoder;    //
import org.springframework.stereotype.Service;

@Service                                                         //给Service接口用
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;    //调用Mapper方法的声明
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override             //@Override指给对应的Service接口的方法用
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        // matches(前端传的明文, 数据库里的密文)，参数顺序别反
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    @Override
    public void register(String username, String password, String nickname) {    //userService判user不重复，密码要正确(与Mapper的数据对比)
        if (userMapper.findByUsername(username) != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);   //实体类的set方法
        // 存库前先加密
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setRole(0);
        userMapper.insert(user);
    }

    @Override
    public User getProfile(Integer userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(null);   // 不把密文带给前端
        return user;
    }

    @Override
    public void updateProfile(Integer userId, String nickname, String avatar) {
        if (nickname == null && avatar == null) {
            throw new RuntimeException("没有要修改的内容");
        }
        User user = new User();
        user.setId(userId);
        user.setNickname(nickname);
        user.setAvatar(avatar);
        userMapper.updateProfile(user);
    }
}