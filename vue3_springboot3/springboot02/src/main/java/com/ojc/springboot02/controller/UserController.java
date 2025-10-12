package com.ojc.springboot02.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.common.Result;
import com.ojc.springboot02.entity.User;
import com.ojc.springboot02.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    UserService userService;

    @PostMapping("/add")
    public Result add(@RequestBody User user) {  //@RequestBody 表示接收json数据
        userService.add(user);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody User user) {
        userService.update(user);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {    //@PathVariable 表示接收路径参数
        userService.delete(id);
        return Result.success();
    }

    @GetMapping("/selectAll")   //http://localhost:9999/user/selectAll
    public Result selectAll(User user) {
        List<User> userList = userService.selectAll(user);
        return Result.success(userList);
    }

    @PostMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<User> list) {
        userService.deleteBatch(list);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "5") Integer pageSize,
                             User user
                             ) {
        PageInfo<User> userList = userService.selectPage(pageNum, pageSize,user);
        return Result.success(userList);
    }

    @GetMapping("/export")   //http://localhost:9999/user/export
    public void export(User user,HttpServletResponse  response) throws Exception {
        String ids = user.getIds();
        if (StrUtil.isNotBlank(ids)){
            String[] idsArr = ids.split(",");
            user.setIdsArr(idsArr);
        }

        //拿到所有数据
        List<User> list = userService.selectAll(user);
        //构建Writer对象
        ExcelWriter writer = ExcelUtil.getWriter(true);
        //设置中文表头
        writer.addHeaderAlias("username","账号");
        writer.addHeaderAlias("name","名称");
        writer.addHeaderAlias("phone","电话");
        writer.addHeaderAlias("email","邮箱");

        writer.setOnlyAlias(true);  //仅拿到已设置的中文表头，不拿到其他字段

        //写出数据到write
        writer.write(list);

        //设置输出的文件名称、输出流的头信息以及浏览器响应的格式
        String fileName = URLEncoder.encode("普通用户信息.xlsx", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");  //固定，复制就行
        response.setHeader("Content-Disposition","attachment;filename=" + fileName);
        //写出到输出流，并关闭write
        ServletOutputStream os = response.getOutputStream();
        writer.flush(os);
        os.close();
        writer.close();
    }

    @PostMapping("/import")  //http://localhost:9999/user/import
    public Result importExcel(MultipartFile file) throws Exception {
        //拿到输入流，构建Reader对象
        InputStream in = file.getInputStream();
        ExcelReader reader = ExcelUtil.getReader(in);
        //通过Reader读取excel 里面的数据
        reader.addHeaderAlias("账号", "username");
        reader.addHeaderAlias("名称", "name");
        reader.addHeaderAlias("电话", "phone");
        reader.addHeaderAlias("邮箱", "email");
        List<User> list = reader.readAll(User.class);  //User.class 表示将数据映射为User对象
        //将数据写到数据库
        for (User user : list){
            userService.add(user);
        }
        return Result.success();
    }


}