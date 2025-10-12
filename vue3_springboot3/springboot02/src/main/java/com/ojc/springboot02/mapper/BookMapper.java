package com.ojc.springboot02.mapper;

import com.ojc.springboot02.entity.Book;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface BookMapper {

    List<Book> selectAll(Book book);

    void insert(Book book);

    @Select("select * from book where name = #{name}")
    Book selectByName(String name);

    void updateById(Book book);

    @Delete("delete from book where id = #{id}")
    void deleteById(Integer id);

    @Select("select * from book where id = #{id}")
    Book selectById(String id);
}
