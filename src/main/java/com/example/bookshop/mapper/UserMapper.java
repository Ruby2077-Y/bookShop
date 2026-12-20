package com.example.bookshop.mapper;

import com.example.bookshop.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    User findByUsername(@Param("username") String username);
//@Param接收#{ }参数
    User selectById(@Param("id") Integer id);

    int insert(User user);

    int updateProfile(User user);   // 只更新 nickname 和 avatar
}