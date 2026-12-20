package com.example.bookshop.controller;   //Controller提供api给前端，让前端调用project功能
                                           //Service调用实现功能的方法
                                           //Mapper写方法

import com.example.bookshop.common.Result;
import com.example.bookshop.entity.User;
import com.example.bookshop.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import com.example.bookshop.common.TokenStore;
import jakarta.servlet.http.HttpServletRequest;

@RestController               //
@RequestMapping("/api/user")  //声明Controller和接口地址，是Post,Delete,update,get的前置
public class UserController { //

    private final UserService userService;
    private final TokenStore tokenStore;

    public UserController(UserService userService, TokenStore tokenStore) {
        this.userService = userService;
        this.tokenStore = tokenStore;
    }   //声明要引用Service的方法

    @PostMapping("/register")      //用@RequestBody接收前端的JSON数据
    public Result<String> register(@RequestBody Map<String, String> body) {
        userService.register(body.get("username"), body.get("password"), body.get("nickname"));  //Controller传参数给Service,从Service拿返回值
        return Result.success("注册成功");
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        User user = userService.login(body.get("username"), body.get("password"));
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        String token = tokenStore.create(user.getId());   // 签发
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);                        // 返回给前端
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        return Result.success(data);
    }

    @PostMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        String token = request.getHeader("token");
        tokenStore.remove(token);
        return Result.success("已退出登录");
    }


    // 查看个人资料
    @GetMapping("/profile")
    public Result profile(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        return Result.success(userService.getProfile(userId));
    }

    // 修改昵称 / 头像
    @PutMapping("/profile")
    public Result updateProfile(HttpServletRequest request,
                                @RequestBody Map<String, String> body) {
        Integer userId = (Integer) request.getAttribute("userId");
        userService.updateProfile(userId, body.get("nickname"), body.get("avatar"));
        return Result.success("资料已更新");
    }
}
