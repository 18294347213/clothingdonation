package com.example.springbootmybatisplus.controller;

import com.example.springbootmybatisplus.common.Result;
import com.example.springbootmybatisplus.entity.SuccessStory;
import com.example.springbootmybatisplus.service.impl.SuccessStoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
        import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/success-story")
public class SuccessStoryController {

    @Autowired
    private SuccessStoryService successStoryService;

    // 获取所有成功案例
    @GetMapping("/list")
    public Result<List<SuccessStory>> getSuccessStory() {
        List<SuccessStory> stores = successStoryService.getSuccessStores();
        return Result.success(stores);
    }

    // 删除成功案例
    @DeleteMapping("/deleteStory/{storyId}")
    public ResponseEntity<Void> deleteStory(@PathVariable Integer storyId) {
        successStoryService.deleteStory(storyId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 新增成功案例
    @PostMapping(path = "/createStory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessStory> createStory(@RequestPart("successStory") String successStoryJson,
                                                    @RequestPart(value = "image1", required = false) MultipartFile image1,
                                                    @RequestPart(value = "image2", required = false) MultipartFile image2,
                                                    @RequestPart(value = "image3", required = false) MultipartFile image3) throws IOException {
        // 解析 JSON 数据
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        SuccessStory successStory = objectMapper.readValue(successStoryJson, SuccessStory.class);

        successStory.setImagePath1(handleImageUpload(image1));
        successStory.setImagePath2(handleImageUpload(image2));
        successStory.setImagePath3(handleImageUpload(image3));

        SuccessStory createdStory = successStoryService.createStory(successStory);
        return new ResponseEntity<>(createdStory, HttpStatus.CREATED);
    }

    @PutMapping("/updateStory/{storyId}")
    public SuccessStory updateStory(@PathVariable Long storyId,
                                    @RequestPart("successStory") String successStoryJson,
                                    @RequestPart(value = "image1", required = false) MultipartFile image1,
                                    @RequestPart(value = "image2", required = false) MultipartFile image2,
                                    @RequestPart(value = "image3", required = false) MultipartFile image3) throws IOException {
        // 解析 JSON 数据
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        SuccessStory successStory = objectMapper.readValue(successStoryJson, SuccessStory.class);

        if (image1 != null && !image1.isEmpty()) {
            successStory.setImagePath1(handleImageUpload(image1));
        }
        if (image2 != null && !image2.isEmpty()) {
            successStory.setImagePath2(handleImageUpload(image2));
        }
        if (image3 != null && !image3.isEmpty()) {
            successStory.setImagePath3(handleImageUpload(image3));
        }

        return successStoryService.updateStory(storyId, successStory);
    }

    private String handleImageUpload(MultipartFile image) throws IOException {
        if (image != null && !image.isEmpty()) {
            // 获取项目静态资源目录的绝对路径
            String staticPath = System.getProperty("user.dir") + "/public/";
            String uploadDir = staticPath + "uploads/";

            // 确保目录存在
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + "." + getFileExtension(image.getOriginalFilename());
            File dest = new File(uploadDir + fileName);

            // 保存文件
            image.transferTo(dest);

            // 存储相对路径（前端可通过 /uploads/文件名 直接访问）
            return "/uploads/" + fileName;
        }
        return null;
    }

    private String getFileExtension(String fileName) {
        int lastIndex = fileName.lastIndexOf(".");
        if (lastIndex != -1) {
            return fileName.substring(lastIndex + 1);
        }
        return "";
    }
}