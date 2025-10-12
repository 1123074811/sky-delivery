package com.ojc.springboot02.mapper;

import com.ojc.springboot02.entity.Notice;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface NoticeMapper {

    List<Notice> selectAll(Notice notice);

    void insert(Notice notice);

    @Select("select * from notice where title = #{title}")
    Notice selectBytitle(String title);

    void updateById(Notice notice);

    @Delete("delete from notice where id = #{id}")
    void deleteById(Integer id);

    @Select("select * from notice where id = #{id}")
    Notice selectById(String id);
}
