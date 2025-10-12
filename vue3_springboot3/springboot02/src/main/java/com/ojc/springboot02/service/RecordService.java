package com.ojc.springboot02.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.Book;
import com.ojc.springboot02.entity.Record;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.BookMapper;
import com.ojc.springboot02.mapper.RecordMapper;
import com.ojc.springboot02.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import javax.management.relation.Role;
import java.util.List;
import java.util.Objects;

@Service
public class RecordService {
    @Resource
    RecordMapper recordMapper;
    @Resource
    BookMapper bookMapper;


    public List<Record> selectAll(Record record){
        return recordMapper.selectAll(record);
    }

    public PageInfo<Record> selectPage(Integer pageNum, Integer pageSize,Record record) {
        Account currentUser = TokenUtils.getCurrentUser();
        if ("USER".equals(currentUser.getRole())){
            record.setUserId(currentUser.getId());
        }
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<Record> recordList = recordMapper.selectAll(record);
        return PageInfo.of(recordList);
    }

    public void add(Record record) {
        record.setTime(DateUtil.now());
        record.setStatus("待审核");
        recordMapper.insert(record);
    }


    public void update(Record record) {
        recordMapper.updateById(record);
        Account currentUser = TokenUtils.getCurrentUser();
        if ("ADMIN".equals(currentUser.getRole()) && "审核通过".equals(record.getStatus())){
            //图书借出
            Book book = bookMapper.selectById(record.getBookId());
            if (ObjectUtil.isNotEmpty(book)){
                book.setNum(book.getNum()-1);
                bookMapper.updateById(book);
            }
        }
        if ("ADMIN".equals(currentUser.getRole()) && "审核拒绝".equals(record.getStatus())){
            //图书归还
            Book book = bookMapper.selectById(record.getBookId());
            if (ObjectUtil.isNotEmpty(book)){
                book.setNum(book.getNum()+1);
                bookMapper.updateById(book);
            }
        }
    }

    public void delete(Integer id) {
        recordMapper.deleteById(id);
    }


    public Record selectById(String id) {
        return recordMapper.selectById(id);
    }
}
