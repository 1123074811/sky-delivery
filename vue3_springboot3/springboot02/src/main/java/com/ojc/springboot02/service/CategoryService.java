package com.ojc.springboot02.service;

import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Category;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.CategoryMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    @Resource
    CategoryMapper categoryMapper;


    public List<Category> selectAll(Category category){
        return categoryMapper.selectAll(category);
    }

    public PageInfo<Category> selectPage(Integer pageNum, Integer pageSize,Category category) {
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<Category> categoryList = categoryMapper.selectAll(category);
        return PageInfo.of(categoryList);
    }

    public void add(Category category) {
        categoryMapper.insert(category);
    }


    public void update(Category category) {
        categoryMapper.updateById(category);
    }

    public void delete(Integer id) {
        categoryMapper.deleteById(id);
    }


    public Category selectById(Integer id) {
        return categoryMapper.selectById(id);
    }
}
