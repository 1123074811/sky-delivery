package com.ojc.springboot02.mapper;

import com.ojc.springboot02.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CategoryMapper {

    List<Category> selectAll(Category category);

    void insert(Category category);

    @Select("select * from category where title = #{title}")
    Category selectBytitle(String title);

    void updateById(Category category);

    @Delete("delete from category where id = #{id}")
    void deleteById(Integer id);

    @Select("select * from category where id = #{id}")
    Category selectById(Integer id);
}
