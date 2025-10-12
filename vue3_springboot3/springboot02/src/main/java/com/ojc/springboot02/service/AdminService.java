package com.ojc.springboot02.service;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.Admin;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.AdminMapper;
import com.ojc.springboot02.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {
    @Resource
    AdminMapper adminMapper;

    public static String admin(String name){
        if ("admin".equals(name)){
            return "欢迎管理员：" + name;
        }
        else {
            throw new CustomerException("账号错误");
        }
    }

    public List<Admin> selectAll(Admin admin){
        return adminMapper.selectAll(admin);
    }

    public PageInfo<Admin> selectPage(Integer pageNum, Integer pageSize,Admin admin) {
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<Admin> adminList = adminMapper.selectAll(admin);
        return PageInfo.of(adminList);
    }

    public void add(Admin admin) {
        Admin dbAdmin = adminMapper.selectByUsername(admin.getUsername());//查询用户名
        if (dbAdmin != null){
            throw new CustomerException("用户已存在");
        }
        //默认密码
        if (StrUtil.isBlank(admin.getPassword())){
            admin.setPassword("admin");
        }
        admin.setRole("ADMIN");
        adminMapper.insert(admin);
    }


    public void update(Admin admin) {
        adminMapper.updateById(admin);
    }

    public void delete(Integer id) {
        adminMapper.deleteById(id);
    }

    public void deleteBatch(List<Admin> list) {
        for (Admin admin : list) {
            adminMapper.deleteById(admin.getId());
        }
    }

    public Admin login(Account account){
        Admin dbAdmin = adminMapper.selectByUsername(account.getUsername());
        if (dbAdmin == null){
            throw new CustomerException("账号不存在");
        }
        //验证密码是否正确
        if (!dbAdmin.getPassword().equals(account.getPassword())){
            throw new CustomerException("账号或密码错误");
        }

        //创建Token并返回给前端
        String token = TokenUtils.createToken(dbAdmin.getId() + "-" + "ADMIN", dbAdmin.getPassword());
        dbAdmin.setToken(token);  // 设置到返回的对象中

        return dbAdmin;
    }

    public Admin selectById(String id) {
        return adminMapper.selectById(id);
    }

    public void updatePassword(Account account) {
        //判断一下用户输入的新密码和确认密码是否一致
        if (!account.getNewPassword().equals(account.getNew2Password())){
            throw new CustomerException("500","新密码和确认密码不一致!");
        }
        //校验一下原密码是否正确
        Account currentUser = TokenUtils.getCurrentUser();
        if (!account.getPassword().equals(currentUser.getPassword())){
            throw new CustomerException("500","原密码错误!");
        }
        //更新密码
        Admin admin = adminMapper.selectById(currentUser.getId().toString());
        admin.setPassword(account.getNewPassword());
        adminMapper.updateById(admin);
    }
}
