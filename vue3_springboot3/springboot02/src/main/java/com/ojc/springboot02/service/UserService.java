package com.ojc.springboot02.service;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.User;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.mapper.UserMapper;
import com.ojc.springboot02.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    @Resource
    UserMapper userMapper;

    public static String user(String name){
        if ("user".equals(name)){
            return "欢迎管理员：" + name;
        }
        else {
            throw new CustomerException("账号错误");
        }
    }

    public List<User> selectAll(User user){
        return userMapper.selectAll(user);
    }

    public PageInfo<User> selectPage(Integer pageNum, Integer pageSize,User user) {
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<User> userList = userMapper.selectAll(user);
        return PageInfo.of(userList);
    }

    public void add(User user) {
        User dbUser = userMapper.selectByUsername(user.getUsername());//查询用户名
        if (dbUser != null){
            throw new CustomerException("用户已存在");
        }
        //默认密码
        if (StrUtil.isBlank(user.getPassword())){
            user.setPassword("123");
        }
        if (StrUtil.isBlank(user.getName())){
            user.setName(user.getUsername());
        }
        user.setRole("USER");
        userMapper.insert(user);
    }


    public void update(User user) {
        userMapper.updateById(user);
    }

    public void delete(Integer id) {
        userMapper.deleteById(id);
    }

    public void deleteBatch(List<User> list) {
        for (User user : list) {
            userMapper.deleteById(user.getId());
        }
    }

    public User login(Account account){
        User dbUser = userMapper.selectByUsername(account.getUsername());
        if (dbUser == null){
            throw new CustomerException("账号不存在");
        }
        //验证密码是否正确
        if (!dbUser.getPassword().equals(account.getPassword())){
            throw new CustomerException("账号或密码错误");
        }

        //创建Token并返回给前端
        String token = TokenUtils.createToken(dbUser.getId() + "-" + "USER", dbUser.getPassword());
        dbUser.setToken(token);  // 设置到返回的对象中
        return dbUser;
    }

    public void register(User user) {
        this.add(user);
    }

    public User selectById(String id) {
        return userMapper.selectById(id);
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
        User user = userMapper.selectById(currentUser.getId().toString());
        user.setPassword(account.getNewPassword());
        userMapper.updateById(user);
    }
}
