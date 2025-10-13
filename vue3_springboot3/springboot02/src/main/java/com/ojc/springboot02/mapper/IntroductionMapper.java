package com.ojc.springboot02.mapper;

import com.ojc.springboot02.entity.Introduction;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface IntroductionMapper {

    List<Introduction> selectAll(Introduction introduction);

    void insert(Introduction introduction);

    @Select("select * from introduction where title = #{title}")
    Introduction selectBytitle(String title);

    void updateById(Introduction introduction);

    @Delete("delete from introduction where id = #{id}")
    void deleteById(Integer id);

    @Select("select * from introduction where id = #{id}")
    Introduction selectById(Integer id);
}
