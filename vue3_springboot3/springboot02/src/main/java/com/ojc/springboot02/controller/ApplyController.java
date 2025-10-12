package com.ojc.springboot02.controller;

import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.common.Result;
import com.ojc.springboot02.entity.Apply;
import com.ojc.springboot02.service.ApplyService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/apply")
public class ApplyController {

    @Resource
    ApplyService applyService;

    @PostMapping("/add")
    public Result add(@RequestBody Apply apply) {  //@RequestBody 表示接收json数据
        applyService.add(apply);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Apply apply) {
        applyService.update(apply);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {    //@PathVariable 表示接收路径参数
        applyService.delete(id);
        return Result.success();
    }

    @GetMapping("/selectAll")   //http://localhost:9999/apply/selectAll
    public Result selectAll(Apply apply) {
        List<Apply> applyList = applyService.selectAll(apply);
        return Result.success(applyList);
    }


    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "5") Integer pageSize,
                             Apply apply
                             ) {
        PageInfo<Apply> applyList = applyService.selectPage(pageNum, pageSize,apply);
        return Result.success(applyList);
    }
}