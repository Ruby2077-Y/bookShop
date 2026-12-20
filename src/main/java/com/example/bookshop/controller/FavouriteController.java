package com.example.bookshop.controller;

import com.example.bookshop.common.Result;
import com.example.bookshop.service.FavouriteService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/favourite")
public class FavouriteController {

    private final FavouriteService favouriteService;

    public FavouriteController(FavouriteService favouriteService) {
        this.favouriteService = favouriteService;
    }

    // 收藏：userId 从 token 取，Body 只需要 bookId
    @PostMapping("/add")
    public Result add(HttpServletRequest request,
                      @RequestBody Map<String, Integer> body) {
        Integer userId = (Integer) request.getAttribute("userId");
        Integer bookId = body.get("bookId");
        boolean ok = favouriteService.addFavourite(userId, bookId);
        return ok ? Result.success("收藏成功") : Result.error("已收藏过该书");
    }

    // 取消收藏：userId 从 token 取
    @DeleteMapping("/remove")
    public Result remove(HttpServletRequest request,
                         @RequestParam Integer bookId) {
        Integer userId = (Integer) request.getAttribute("userId");
        favouriteService.removeFavourite(userId, bookId);
        return Result.success("已取消收藏");
    }

    // 我的收藏列表：只查当前登录用户
    @GetMapping("/list")
    public Result list(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        return Result.success(favouriteService.listFavourites(userId));
    }

    // 是否已收藏
    @GetMapping("/check")
    public Result check(HttpServletRequest request,
                        @RequestParam Integer bookId) {
        Integer userId = (Integer) request.getAttribute("userId");
        return Result.success(favouriteService.isFavourited(userId, bookId));
    }
}