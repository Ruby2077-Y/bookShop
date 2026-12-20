package com.example.bookshop.mapper;

import com.example.bookshop.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BookMapper {

    // 图书列表：书名模糊搜索 + 分类筛选，两个条件都可空
    List<Book> selectList(@Param("title") String title,
                          @Param("categoryId") Integer categoryId);

    // 图书详情
    Book selectById(@Param("id") Integer id);

    int insertBook(Book book);

    int updateBook(Book book);

    int deleteBook(@Param("id")  Integer id);

    int offShelf(@Param("id") Integer id);
}