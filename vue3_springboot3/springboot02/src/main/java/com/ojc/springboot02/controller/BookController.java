package com.ojc.springboot02.controller;

import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.common.Result;
import com.ojc.springboot02.entity.Book;
import com.ojc.springboot02.service.BookService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/book")
public class BookController {

    @Resource
    BookService bookService;

    @PostMapping("/add")
    public Result add(@RequestBody Book book) {  //@RequestBody 表示接收json数据
        bookService.add(book);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Book book) {
        bookService.update(book);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {    //@PathVariable 表示接收路径参数
        bookService.delete(id);
        return Result.success();
    }

    @GetMapping("/selectAll")   //http://localhost:9999/book/selectAll
    public Result selectAll(Book book) {
        List<Book> bookList = bookService.selectAll(book);
        return Result.success(bookList);
    }


    @GetMapping("/selectPage")  //http://localhost:9999/book/selectPage?pageNum=1&pageSize=5
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "5") Integer pageSize,
                             Book book
                             ) {
        PageInfo<Book> bookList = bookService.selectPage(pageNum, pageSize,book);
        return Result.success(bookList);
    }
}