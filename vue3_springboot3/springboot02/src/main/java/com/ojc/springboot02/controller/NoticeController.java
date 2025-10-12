package com.ojc.springboot02.controller;

import com.github.pagehelper.PageInfo;
import com.ojc.springboot02.common.Result;
import com.ojc.springboot02.entity.Notice;
import com.ojc.springboot02.service.NoticeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    NoticeService noticeService;

    @PostMapping("/add")
    public Result add(@RequestBody Notice notice) {  //@RequestBody 表示接收json数据
        noticeService.add(notice);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Notice notice) {
        noticeService.update(notice);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {    //@PathVariable 表示接收路径参数
        noticeService.delete(id);
        return Result.success();
    }

    @GetMapping("/selectAll")   //http://localhost:9999/notice/selectAll
    public Result selectAll(Notice notice) {
        List<Notice> noticeList = noticeService.selectAll(notice);
        return Result.success(noticeList);
    }


    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "5") Integer pageSize,
                             Notice notice
                             ) {
        PageInfo<Notice> noticeList = noticeService.selectPage(pageNum, pageSize,notice);
        return Result.success(noticeList);
    }
}