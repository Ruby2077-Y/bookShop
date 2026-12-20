package com.example.bookshop.mapper;

import com.example.bookshop.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FavouriteMapper {

    // 查是否已收藏（返回条数）
    int checkExists(@Param("userId") Integer userId,
                    @Param("bookId") Integer bookId);

    // 新增收藏
    int insertFavourite(@Param("userId") Integer userId,
                       @Param("bookId") Integer bookId);

    // 取消收藏
    int deleteFavourite(@Param("userId") Integer userId,
                       @Param("bookId") Integer bookId);

    // 我的收藏列表（联表 books）
    List<Book> listByUserId(@Param("userId") Integer userId);
}