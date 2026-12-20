package com.example.bookshop.service.impl;

import com.example.bookshop.entity.Comment;
import com.example.bookshop.mapper.CommentMapper;
import com.example.bookshop.service.CommentService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    public CommentServiceImpl(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    @Override
    public boolean addComment(Integer userId, Integer bookId, String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        return commentMapper.insertComment(userId, bookId, content) > 0;
    }

    @Override
    public List<Comment> listByBookId(Integer bookId) {
        return commentMapper.listByBookId(bookId);
    }

    @Override
    public boolean removeComment(Integer commentId, Integer userId) {
        return commentMapper.deleteComment(commentId, userId) > 0;
    }
}
