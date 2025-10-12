package com.ojc.springboot02.controller;

import com.ojc.springboot02.common.Result;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.Admin;
import com.ojc.springboot02.entity.User;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.service.AdminService;
import com.ojc.springboot02.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
public class WebController {

    @Resource
    AdminService adminService;
    @Resource
    UserService userService;

    @GetMapping("/hello")
    public String hello() {
        return "hello world";
    }

    @GetMapping("/admin")
    public Result admin(String name) {
        String result = AdminService.admin(name);
        return Result.success(result);
    }

    @PostMapping("/login")
    public Result login(@RequestBody Account account){
        Account dbAccout = null;
        if ("ADMIN".equals(account.getRole())){
            dbAccout = adminService.login(account);
        }
        else if ("USER".equals(account.getRole())){
            dbAccout = userService.login(account);
        } else {
            throw new CustomerException("非法请求");
        }
        return Result.success(dbAccout);
    }
    @PostMapping("/register")
    public Result register(@RequestBody User user){
        userService.register(user);
        return Result.success();
    }

    @PostMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account){
        if ("ADMIN".equals(account.getRole())){
            adminService.updatePassword(account);
        }
        if ("USER".equals(account.getRole())){
            userService.updatePassword(account);
        }
        return Result.success();
    }
}
