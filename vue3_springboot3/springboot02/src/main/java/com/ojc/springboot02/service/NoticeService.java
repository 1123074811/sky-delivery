package com.ojc.springboot02.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.Notice;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.NoticeMapper;
import com.ojc.springboot02.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeService {
    @Resource
    NoticeMapper noticeMapper;


    public List<Notice> selectAll(Notice notice){
        return noticeMapper.selectAll(notice);
    }

    public PageInfo<Notice> selectPage(Integer pageNum, Integer pageSize,Notice notice) {
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> noticeList = noticeMapper.selectAll(notice);
        return PageInfo.of(noticeList);
    }

    public void add(Notice notice) {
        notice.setTime(DateUtil.now());
        Notice dbNotice = noticeMapper.selectBytitle(notice.getTitle());//查询用户名
        if (dbNotice != null){
            throw new CustomerException("该公告已存在");
        }
        noticeMapper.insert(notice);
    }


    public void update(Notice notice) {
        noticeMapper.updateById(notice);
    }

    public void delete(Integer id) {
        noticeMapper.deleteById(id);
    }


    public Notice selectById(String id) {
        return noticeMapper.selectById(id);
    }
}
