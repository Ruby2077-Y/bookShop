package com.example.bookshop.mapper;

import com.example.bookshop.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CommentMapper {

    // 发表评论
    int insertComment(@Param("userId") Integer userId,
                      @Param("bookId") Integer bookId,
                      @Param("content") String content);

    // 某本书的评论列表（联表带评论人昵称）
    List<Comment> listByBookId(@Param("bookId") Integer bookId);

    // 删除自己的评论
    int deleteComment(@Param("id") Integer id,
                      @Param("userId") Integer userId);
}
