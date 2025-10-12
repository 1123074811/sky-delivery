package com.ojc.springboot02.service;

import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.Introduction;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.IntroductionMapper;
import com.ojc.springboot02.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IntroductionService {
    @Resource
    IntroductionMapper introductionMapper;


    public List<Introduction> selectAll(Introduction introduction){
        return introductionMapper.selectAll(introduction);
    }

    public PageInfo<Introduction> selectPage(Integer pageNum, Integer pageSize,Introduction introduction) {
        //查之前要先给他条件
        Account currentUser = TokenUtils.getCurrentUser();
        if ("USER".equals(currentUser.getRole())){
            introduction.setUserId(currentUser.getId());
        }
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<Introduction> introductionList = introductionMapper.selectAll(introduction);
        return PageInfo.of(introductionList);
    }

    public void add(Introduction introduction) {
        Account currentUser = TokenUtils.getCurrentUser();
        introduction.setUserId(currentUser.getId());
        introduction.setTime(DateUtil.now());
        Introduction dbIntroduction = introductionMapper.selectBytitle(introduction.getTitle());//查询用户名
        if (dbIntroduction != null){
            throw new CustomerException("该攻略已存在");
        }
        introductionMapper.insert(introduction);
    }


    public void update(Introduction introduction) {
        introductionMapper.updateById(introduction);
    }

    public void delete(Integer id) {
        introductionMapper.deleteById(id);
    }


    public Introduction selectById(String id) {
        return introductionMapper.selectById(id);
    }
}
