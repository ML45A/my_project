package com.movieticket.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Component
public class OssUtil {

    @Autowired
    private OSS ossClient;

    @Value("${oss.bucketName}")
    private String bucketName;

    @Value("${oss.endpoint}")
    private String endpoint;

    @Value("${oss.publicEndpoint}")
    private String publicEndpoint;

    public String uploadFile(MultipartFile file, String dir) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String fileName = dir + "/" + UUID.randomUUID() + extension;

        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());
            ossClient.putObject(bucketName, fileName, file.getInputStream(), metadata);
            return "https://" + bucketName + "." + publicEndpoint + "/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    public String uploadMovieCover(MultipartFile file) {
        return uploadFile(file, "movies");
    }

    public String uploadUserAvatar(MultipartFile file) {
        return uploadFile(file, "avatars");
    }

    public String uploadCinemaAvatar(MultipartFile file) {
        return uploadFile(file, "cinemas");
    }
}
