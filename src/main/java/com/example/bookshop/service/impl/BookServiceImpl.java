package com.example.bookshop.service.impl;

import com.example.bookshop.entity.Book;
import com.example.bookshop.mapper.BookMapper;
import com.example.bookshop.mapper.UserMapper;
import com.example.bookshop.service.BookService;
import org.springframework.stereotype.Service;
import java.util.List;

import com.example.bookshop.entity.User;

@Service
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    // 构造器注入 Mapper
    public BookServiceImpl(BookMapper bookMapper, UserMapper userMapper) {
        this.bookMapper = bookMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<Book> listBooks(String title, Integer categoryId) {
        return bookMapper.selectList(title, categoryId);
    }

    @Override
    public Book getBookById(Integer id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        return book;
    }

    // 私有：校验是否管理员
    private void checkAdmin(Integer adminId) {
        User user = userMapper.selectById(adminId);
        if (user == null || user.getRole() == null || user.getRole() != 1) {
            throw new RuntimeException("无管理员权限");
        }
    }

    @Override
    public void addBook(Integer adminId, Book book) {
        checkAdmin(adminId);
        if (book.getStatus() == null) {
            book.setStatus(1);
        }
        bookMapper.insertBook(book);
    }

    @Override
    public void updateBook(Integer adminId, Book book) {
        checkAdmin(adminId);
        bookMapper.updateBook(book);
    }

    @Override
    public void offShelf(Integer adminId, Integer bookId) {
        checkAdmin(adminId);
        bookMapper.offShelf(bookId);
    }

    @Override
    public void deleteBook(Integer adminId, Integer bookId) {
        checkAdmin(adminId);
        bookMapper.deleteBook(bookId);
    }
}


