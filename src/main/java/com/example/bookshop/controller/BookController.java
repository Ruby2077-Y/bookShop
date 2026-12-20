package com.example.bookshop.controller;

import com.example.bookshop.common.Result;
import com.example.bookshop.entity.Book;
import com.example.bookshop.service.BookService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/book")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // 图书列表：游客可访问，保持原样
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) String title,
                       @RequestParam(required = false) Integer categoryId) {
        List<Book> list = bookService.listBooks(title, categoryId);
        return Result.success(list);
    }

    // 图书详情：游客可访问，保持原样
    @GetMapping("/{id}")
    public Result detail(@PathVariable Integer id) {
        Book book = bookService.getBookById(id);
        return Result.success(book);
    }

    // 新增图书：adminId 从 token 取
    @PostMapping("/admin/add")
    public Result add(HttpServletRequest request, @RequestBody Book book) {
        Integer adminId = (Integer) request.getAttribute("userId");
        bookService.addBook(adminId, book);
        return Result.success("图书新增成功");
    }

    // 修改图书：adminId 从 token 取
    @PutMapping("/admin/update")
    public Result update(HttpServletRequest request, @RequestBody Book book) {
        Integer adminId = (Integer) request.getAttribute("userId");
        bookService.updateBook(adminId, book);
        return Result.success("图书修改成功");
    }

    // 下架：adminId 从 token 取
    @PutMapping("/admin/offShelf")
    public Result offShelf(HttpServletRequest request,
                           @RequestParam Integer bookId) {
        Integer adminId = (Integer) request.getAttribute("userId");
        bookService.offShelf(adminId, bookId);
        return Result.success("已下架");
    }

    // 删除：adminId 从 token 取
    @DeleteMapping("/admin/delete")
    public Result delete(HttpServletRequest request,
                         @RequestParam Integer bookId) {
        Integer adminId = (Integer) request.getAttribute("userId");
        bookService.deleteBook(adminId, bookId);
        return Result.success("已删除");
    }
}