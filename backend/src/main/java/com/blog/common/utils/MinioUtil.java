package com.blog.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.blog.common.exception.BusinessException;
import com.blog.config.MinioProperties;
import io.minio.*;
import io.minio.errors.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

/**
 * MinIO 文件上传工具类
 */
@Slf4j
@Component
public class MinioUtil {
    
    @Autowired
    private MinioClient minioClient;
    
    @Autowired
    private MinioProperties minioProperties;
    
    /**
     * 检查存储桶是否存在
     */
    public boolean bucketExists(String bucketName) {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build());
        } catch (Exception e) {
            log.error("检查存储桶失败：{}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 创建存储桶
     */
    public void createBucket(String bucketName) {
        try {
            if (!bucketExists(bucketName)) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .build());
                log.info("创建存储桶成功：{}", bucketName);
            }
        } catch (Exception e) {
            log.error("创建存储桶失败：{}", e.getMessage());
            throw new BusinessException("创建存储桶失败");
        }
    }
    
    /**
     * 上传文件
     * 
     * @param file 文件
     * @param folder 文件夹（如：covers、avatars、images）
     * @return 文件访问 URL
     */
    public String uploadFile(MultipartFile file, String folder) {
        try {
            // 检查文件
            if (file == null || file.isEmpty()) {
                throw new BusinessException("文件不能为空");
            }
            
            // 检查存储桶
            String bucketName = minioProperties.getBucketName();
            if (!bucketExists(bucketName)) {
                createBucket(bucketName);
            }
            
            // 获取原始文件名和扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            // 生成文件名：folder/yyyy/MM/dd/uuid.ext
            String datePath = DateUtil.format(new Date(), "yyyy/MM/dd");
            String filename = IdUtil.simpleUUID() + extension;
            String objectName = folder + "/" + datePath + "/" + filename;
            
            // 上传文件
            InputStream inputStream = file.getInputStream();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            
            inputStream.close();
            
            // 返回文件访问 URL
            String fileUrl = minioProperties.getEndpoint() + "/" + bucketName + "/" + objectName;
            log.info("文件上传成功：{}", fileUrl);
            return fileUrl;
            
        } catch (Exception e) {
            log.error("文件上传失败：{}", e.getMessage(), e);
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除文件
     * 
     * @param objectName 文件对象名称
     */
    public void deleteFile(String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(objectName)
                    .build());
            log.info("文件删除成功：{}", objectName);
        } catch (Exception e) {
            log.error("文件删除失败：{}", e.getMessage());
            throw new BusinessException("文件删除失败");
        }
    }
    
    /**
     * 获取文件访问 URL
     * 
     * @param objectName 文件对象名称
     * @return 文件访问 URL
     */
    public String getFileUrl(String objectName) {
        return minioProperties.getEndpoint() + "/" + minioProperties.getBucketName() + "/" + objectName;
    }
}
