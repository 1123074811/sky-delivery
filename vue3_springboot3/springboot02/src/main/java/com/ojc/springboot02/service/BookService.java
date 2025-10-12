package com.ojc.springboot02.service;

import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Book;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.BookMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {
    @Resource
    BookMapper bookMapper;


    public List<Book> selectAll(Book book){
        return bookMapper.selectAll(book);
    }

    public PageInfo<Book> selectPage(Integer pageNum, Integer pageSize,Book book) {
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<Book> bookList = bookMapper.selectAll(book);
        return PageInfo.of(bookList);
    }

    public void add(Book book) {
        Book dbBook = bookMapper.selectBytitle(book.getName());//查询用户名
        if (dbBook != null){
            throw new CustomerException("该图书已存在");
        }
        bookMapper.insert(book);
    }


    public void update(Book book) {
        bookMapper.updateById(book);
    }

    public void delete(Integer id) {
        bookMapper.deleteById(id);
    }


    public Book selectById(String id) {
        return bookMapper.selectById(id);
    }
}
