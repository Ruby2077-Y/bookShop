package com.example.bookshop.controller;

import com.example.bookshop.common.Result;
import com.example.bookshop.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // 发表评论：userId 从 token 取
    @PostMapping("/add")
    public Result add(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Integer userId = (Integer) request.getAttribute("userId");
        Integer bookId = (Integer) body.get("bookId");
        String content = (String) body.get("content");
        boolean ok = commentService.addComment(userId, bookId, content);
        return ok ? Result.success("评论成功") : Result.error("评论内容不能为空");
    }

    // 某本书的评论列表：不需要用户身份，参数保留
    @GetMapping("/list")
    public Result list(@RequestParam Integer bookId) {
        return Result.success(commentService.listByBookId(bookId));
    }

    // 删除自己的评论：userId 从 token 取
    @DeleteMapping("/remove")
    public Result remove(HttpServletRequest request,
                         @RequestParam Integer commentId) {
        Integer userId = (Integer) request.getAttribute("userId");
        commentService.removeComment(commentId, userId);
        return Result.success("已删除评论");
    }
}