package com.ojc.springboot02.controller;

import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.common.Result;
import com.ojc.springboot02.entity.Record;
import com.ojc.springboot02.service.RecordService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/record")
public class RecordController {

    @Resource
    RecordService recordService;

    @PostMapping("/add")
    public Result add(@RequestBody Record record) {  //@RequestBody 表示接收json数据
        recordService.add(record);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Record record) {
        recordService.update(record);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {    //@PathVariable 表示接收路径参数
        recordService.delete(id);
        return Result.success();
    }

    @GetMapping("/selectAll")   //http://localhost:9999/record/selectAll
    public Result selectAll(Record record) {
        List<Record> recordList = recordService.selectAll(record);
        return Result.success(recordList);
    }


    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "5") Integer pageSize,
                             Record record
                             ) {
        PageInfo<Record> recordList = recordService.selectPage(pageNum, pageSize,record);
        return Result.success(recordList);
    }
}