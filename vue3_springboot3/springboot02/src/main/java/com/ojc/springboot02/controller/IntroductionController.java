package com.ojc.springboot02.controller;

import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.common.Result;
import com.ojc.springboot02.entity.Introduction;
import com.ojc.springboot02.service.IntroductionService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/introduction")
public class IntroductionController {

    @Resource
    IntroductionService introductionService;

    @PostMapping("/add")
    public Result add(@RequestBody Introduction introduction) {  //@RequestBody 表示接收json数据
        introductionService.add(introduction);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Introduction introduction) {
        introductionService.update(introduction);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {    //@PathVariable 表示接收路径参数
        introductionService.delete(id);
        return Result.success();
    }

    @GetMapping("/selectAll")   //http://localhost:9999/introduction/selectAll
    public Result selectAll(Introduction introduction) {
        List<Introduction> introductionList = introductionService.selectAll(introduction);
        return Result.success(introductionList);
    }


    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "5") Integer pageSize,
                             Introduction introduction
                             ) {
        PageInfo<Introduction> introductionList = introductionService.selectPage(pageNum, pageSize,introduction);
        return Result.success(introductionList);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Introduction introduction = introductionService.selectById(id);
        return Result.success(introduction);
    }
}