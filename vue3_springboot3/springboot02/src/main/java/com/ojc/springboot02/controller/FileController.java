package com.ojc.springboot02.controller;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import com.ojc.springboot02.common.Result;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 处理文件的上传和下载相关的接口
 */

@RestController
@RequestMapping("/files")
public class FileController {
    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) throws Exception {
        //找到文件位置
        String filePath = System.getProperty("user.dir") + "/files/";
        if (!FileUtil.isDirectory(filePath)){
            FileUtil.mkdir(filePath);
        }
        byte[] bytes = file.getBytes();
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        //写入文件
        FileUtil.writeBytes(bytes,filePath + fileName);
        String url = "http://localhost:9999/files/download/" + fileName;   //访问路径
        return Result.success(url);
    }




    @GetMapping("/download/{fileName}")  //http://localhost:9999/files/download/1.png
    public void download(@PathVariable String fileName, HttpServletResponse response) throws Exception {
        //找到文件位置
        String filePath = System.getProperty("user.dir") + "/files/";  //获取到当前项目的根路径
        String realPath = filePath + fileName;  //找到具体文件的位置
        boolean exists = FileUtil.exist(realPath);
        if (!exists){
            throw new RuntimeException("文件不存在");
        }
        //读取文件的字节流
        byte[] bytes = FileUtil.readBytes(realPath);
        ServletOutputStream os = response.getOutputStream() ;
        //以附件形式下载文件
//        response.addHeader("Content-Disposition","attachment;filename=" + fileName);
//        response.setContentType("application/octet-stream");

        os.write(bytes);
        os.flush();   //刷新
        os.close();
    }

    /**
     * wang-editor编辑器文件上传接口
     */
    @PostMapping("/wang/upload")
    public Map<String, Object> wangEditorUpload(MultipartFile file) {
        String flag = System.currentTimeMillis() + "";
        String fileName = file.getOriginalFilename();
        try {
            // 文件存储形式：时间戳-文件名
            String filePath = System.getProperty("user.dir") + "/files/";
            FileUtil.writeBytes(file.getBytes(), filePath + flag + "-" + fileName);
            System.out.println(fileName + "--上传成功");
            Thread.sleep(1L);
        } catch (Exception e) {
            System.err.println(fileName + "--文件上传失败");
        }

        String http = "http://localhost:9999/files/download/";
        Map<String, Object> resMap = new HashMap<>();
        // wangEditor上传图片成功后，需要返回的参数
        resMap.put("errno", 0);
        resMap.put("data", CollUtil.newArrayList(Dict.create().set("url", http + flag + "-" + fileName)));
        return resMap;
    }
}
