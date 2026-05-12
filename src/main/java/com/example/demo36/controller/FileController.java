package com.example.demo36.controller;

import com.example.demo36.dto.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/upload")
@Api(tags = "文件上传", description = "提供文件上传功能")
public class FileController {

    @Value("${upload.filePath:D:/img}")
    private String filePath;

    @PostConstruct
    public void init() {
        // 去除配置路径的首尾空格
        if (filePath != null) {
            filePath = filePath.trim();
        }
    }

    @ApiOperation(value = "获取图片", notes = "通过文件名获取已上传的图片")
    @GetMapping("/images/{filename}")
    @ResponseBody
    public byte[] getImage(@PathVariable String filename) {
        try {
            // 安全检查：只允许获取avatar_开头的文件
            if (!filename.startsWith("avatar_")) {
                throw new RuntimeException("不支持的文件名");
            }
            Path imagePath = Paths.get(filePath, filename);
            File file = imagePath.toFile();
            if (!file.exists() || !file.isFile()) {
                throw new RuntimeException("文件不存在: " + filename);
            }
            return Files.readAllBytes(imagePath);
        } catch (Exception e) {
            log.error("获取图片失败: {}", filename, e);
            throw new RuntimeException("获取图片失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "上传头像", notes = "上传用户头像图片，返回访问路径")
    @PostMapping("/avatar")
    public R<String> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {

        if (file.isEmpty()) {
            return R.error(400, "请选择要上传的文件");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return R.error(400, "只能上传图片文件");
        }

        // 验证文件大小（最大2MB）
        if (file.getSize() > 2 * 1024 * 1024) {
            return R.error(400, "图片大小不能超过2MB");
        }

        try {
            // 创建上传目录
            File uploadDir = new File(filePath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成文件名：avatar_用户id_时间戳_随机UUID
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String fileName = "avatar_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;

            // 保存文件
            Path filePathObj = Paths.get(filePath, fileName);
            Files.write(filePathObj, file.getBytes());

            // 返回访问路径 - 改为使用 /api/upload/images/{filename}
            String accessPath = "/api/upload/images/" + fileName;
            log.info("头像上传成功: {}", accessPath);

            return R.ok("上传成功", accessPath);

        } catch (IOException e) {
            log.error("头像上传失败", e);
            return R.error(500, "上传失败: " + e.getMessage());
        }
    }
}