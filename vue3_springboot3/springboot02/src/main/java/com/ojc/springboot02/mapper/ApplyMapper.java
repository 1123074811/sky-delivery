package com.ojc.springboot02.mapper;

import com.ojc.springboot02.entity.Apply;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ApplyMapper {

    List<Apply> selectAll(Apply apply);

    void insert(Apply apply);

    @Select("select * from apply where title = #{title}")
    Apply selectBytitle(String title);

    void updateById(Apply apply);

    @Delete("delete from apply where id = #{id}")
    void deleteById(Integer id);

    @Select("select * from apply where id = #{id}")
    Apply selectById(String id);
}
