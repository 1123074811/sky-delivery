package com.ojc.springboot02.service;

import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.Apply;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.ApplyMapper;
import com.ojc.springboot02.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplyService {
    @Resource
    ApplyMapper applyMapper;


    public List<Apply> selectAll(Apply apply){
        return applyMapper.selectAll(apply);
    }

    public PageInfo<Apply> selectPage(Integer pageNum, Integer pageSize,Apply apply) {
        Account account = TokenUtils.getCurrentUser();
        if ("USER".equals(account.getRole())){
            apply.setUserId(account.getId());
        }
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<Apply> applyList = applyMapper.selectAll(apply);
        return PageInfo.of(applyList);
    }

    public void add(Apply apply) {
        apply.setTime(DateUtil.now());
        apply.setStatus("待审核");
        apply.setUserId(TokenUtils.getCurrentUser().getId());
        applyMapper.insert(apply);
    }


    public void update(Apply apply) {
        applyMapper.updateById(apply);
    }

    public void delete(Integer id) {
        applyMapper.deleteById(id);
    }


    public Apply selectById(String id) {
        return applyMapper.selectById(id);
    }
}
