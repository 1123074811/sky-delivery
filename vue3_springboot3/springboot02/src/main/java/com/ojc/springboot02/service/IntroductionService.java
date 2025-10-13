package com.ojc.springboot02.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HtmlUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.Category;
import com.ojc.springboot02.entity.Introduction;
import com.ojc.springboot02.entity.User;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.CategoryMapper;
import com.ojc.springboot02.mapper.IntroductionMapper;
import com.ojc.springboot02.mapper.UserMapper;
import com.ojc.springboot02.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IntroductionService {
    @Resource
    IntroductionMapper introductionMapper;
    @Resource
    UserMapper userMapper;
    @Autowired
    private CategoryMapper categoryMapper;


    public List<Introduction> selectAll(Introduction introduction){
        List<Introduction> introductions = introductionMapper.selectAll(introduction);
        for (Introduction dbIntroduction : introductions) {
            // 检查content是否为null，然后截取部分内容作为description
            if (dbIntroduction.getContent() != null) {
                // 先清理HTML标签
                String cleanContent = HtmlUtil.cleanHtmlTag(dbIntroduction.getContent());
                // 按行数截取，支持多种换行符格式
                String[] lines = cleanContent.split("\r?\n"); // 匹配\r\n或\n
                // 确保description字段不为null
                if (lines.length == 0) {
                    dbIntroduction.setDescription("暂无内容");
                } else {
                    // 保留前5行
                    StringBuilder sb = new StringBuilder();
                    int lineCount = Math.min(lines.length, 5);
                    for (int i = 0; i < lineCount; i++) {
                        sb.append(lines[i]);
                        if (i < lineCount - 1) {
                            sb.append("\n");
                        }
                    }
                    // 如果超过5行，添加省略号
                    if (lines.length > 5) {
                        sb.append("...");
                    }
                    dbIntroduction.setDescription(sb.toString());
                }
            } else {
                // 如果content为null，设置默认description
                dbIntroduction.setDescription("暂无内容");
            }
        }
        return introductions;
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


    public Introduction selectById(Integer id) {
        Introduction dbIntroduction = introductionMapper.selectById(id);
        //先拿到categoryId
        Integer categoryId = dbIntroduction.getCategoryId();
        Integer userId = dbIntroduction.getUserId();
        //通过categoryId从category表里查出分类数据
        Category category = categoryMapper.selectById(categoryId);
        User user = userMapper.selectById(userId.toString());
        if (ObjectUtil.isNotEmpty(category)){
            //把分类的title赋给categoryTitle
            dbIntroduction.setCategoryTitle(category.getTitle());
        }
        if (ObjectUtil.isNotEmpty(user)){
            //把用户的name赋给userName
            dbIntroduction.setUserName(user.getName());
            dbIntroduction.setUserAvatar(user.getAvatar());
        }
        return dbIntroduction;
    }
}
