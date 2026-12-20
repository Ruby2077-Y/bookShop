package com.example.bookshop.service;

import com.example.bookshop.entity.Comment;
import java.util.List;

public interface CommentService {

    boolean addComment(Integer userId, Integer bookId, String content);

    List<Comment> listByBookId(Integer bookId);

    boolean removeComment(Integer commentId, Integer userId);
}
