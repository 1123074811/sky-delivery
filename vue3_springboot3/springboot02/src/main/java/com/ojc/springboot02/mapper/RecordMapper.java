package com.ojc.springboot02.mapper;

import com.ojc.springboot02.entity.Record;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RecordMapper {

    List<Record> selectAll(Record record);

    void insert(Record record);

    @Select("select * from record where title = #{title}")
    Record selectBytitle(String title);

    void updateById(Record record);

    @Delete("delete from record where id = #{id}")
    void deleteById(Integer id);

    @Select("select * from record where id = #{id}")
    Record selectById(String id);
}
