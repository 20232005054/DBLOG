package com.blog.controller;

import com.blog.common.Result;
import com.blog.common.exception.BusinessException;
import com.blog.common.utils.MinioUtil;
import com.blog.vo.UploadVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * 文件上传控制器
 */
@Slf4j
@Tag(name = "文件上传")
@RestController
@RequestMapping("/api/upload")
public class UploadController {
    
    @Autowired
    private MinioUtil minioUtil;
    
    // 允许的图片格式
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );
    
    // 允许的音频格式
    private static final List<String> ALLOWED_AUDIO_TYPES = Arrays.asList(
            "audio/mpeg", "audio/mp3", "audio/wav", "audio/ogg"
    );
    
    // 图片最大大小：5MB
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    
    // 音频最大大小：10MB
    private static final long MAX_AUDIO_SIZE = 10 * 1024 * 1024;
    
    /**
     * 上传图片（文章封面、用户头像等）
     */
    @Operation(summary = "上传图片")
    @PostMapping("/image")
    public Result<UploadVO> uploadImage(
            @Parameter(description = "图片文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "图片类型（cover-封面, avatar-头像, image-普通图片）") 
            @RequestParam(defaultValue = "image") String type) {
        
        // 验证文件
        validateFile(file, ALLOWED_IMAGE_TYPES, MAX_IMAGE_SIZE, "图片");
        
        // 根据类型确定文件夹
        String folder = switch (type) {
            case "cover" -> "covers";
            case "avatar" -> "avatars";
            default -> "images";
        };
        
        // 上传文件
        String url = minioUtil.uploadFile(file, folder);
        
        // 构造响应
        UploadVO vo = new UploadVO(
                url,
                file.getOriginalFilename(),
                file.getSize(),
                file.getContentType()
        );
        
        return Result.success(vo);
    }
    
    /**
     * 上传音频（背景音乐）
     */
    @Operation(summary = "上传音频")
    @PostMapping("/audio")
    public Result<UploadVO> uploadAudio(
            @Parameter(description = "音频文件") @RequestParam("file") MultipartFile file) {
        
        // 验证文件
        validateFile(file, ALLOWED_AUDIO_TYPES, MAX_AUDIO_SIZE, "音频");
        
        // 上传文件
        String url = minioUtil.uploadFile(file, "music");
        
        // 构造响应
        UploadVO vo = new UploadVO(
                url,
                file.getOriginalFilename(),
                file.getSize(),
                file.getContentType()
        );
        
        return Result.success(vo);
    }
    
    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file, List<String> allowedTypes, 
                              long maxSize, String fileTypeName) {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType.toLowerCase())) {
            throw new BusinessException("不支持的" + fileTypeName + "格式，支持的格式：" + allowedTypes);
        }
        
        // 检查文件大小
        if (file.getSize() > maxSize) {
            throw new BusinessException(fileTypeName + "大小不能超过 " + (maxSize / 1024 / 1024) + "MB");
        }
        
        log.info("文件验证通过：{}, 大小：{} bytes, 类型：{}", 
                file.getOriginalFilename(), file.getSize(), contentType);
    }
}
