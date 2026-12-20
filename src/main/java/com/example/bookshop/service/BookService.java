package com.example.bookshop.service;

import com.example.bookshop.entity.Book;
import java.util.List;

public interface BookService {

    // 图书列表：title 可空（书名模糊搜索），categoryId 可空（分类筛选）
    List<Book> listBooks(String title, Integer categoryId);

    // 图书详情
    Book getBookById(Integer id);

    void addBook(Integer adminId, Book book);

    void updateBook(Integer adminId, Book book);

    void offShelf(Integer adminId, Integer bookId);

    void deleteBook(Integer adminId, Integer bookId);
}