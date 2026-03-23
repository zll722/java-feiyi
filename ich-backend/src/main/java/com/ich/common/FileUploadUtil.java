package com.ich.common;

import cn.hutool.core.util.IdUtil;
import com.ich.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * 本地文件上传工具类
 *
 * <p>上传策略：按 年/月/日 三级目录存储，文件名使用 Snowflake ID + 原始后缀，避免重名。
 * <p>基础校验：
 * <ul>
 *   <li>图片（IMAGE）：jpg/jpeg/png/gif/webp，≤ 20MB</li>
 *   <li>视频（VIDEO）：mp4/avi/mov/mkv/flv，≤ 500MB</li>
 *   <li>文献（DOCUMENT）：pdf/doc/docx，≤ 50MB</li>
 * </ul>
 * <p>生产环境建议替换为 OSS 上传（阿里云/腾讯云），接口签名兼容当前返回 URL 格式。
 */
@Component
public class FileUploadUtil {

    private static final List<String> IMAGE_EXT    = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final List<String> VIDEO_EXT    = Arrays.asList("mp4", "avi", "mov", "mkv", "flv");
    private static final List<String> DOCUMENT_EXT = Arrays.asList("pdf", "doc", "docx");

    private static final long IMAGE_MAX_SIZE    = 20L  * 1024 * 1024;    // 20 MB
    private static final long VIDEO_MAX_SIZE    = 500L * 1024 * 1024;    // 500 MB
    private static final long DOCUMENT_MAX_SIZE = 50L  * 1024 * 1024;    // 50 MB

    /** 本地存储根目录（在 application.yml 中配置） */
    @Value("${ich.upload.base-path:D:/upload/ich}")
    private String basePath;

    /** 对外访问的 URL 前缀（在 application.yml 中配置） */
    @Value("${ich.upload.base-url:http://localhost:8080/files}")
    private String baseUrl;

    /**
     * 上传文件并返回可访问 URL
     *
     * @param file 上传的 MultipartFile
     * @param type 资料类型：IMAGE / VIDEO / DOCUMENT
     * @return 可访问的文件 URL
     */
    public String upload(MultipartFile file, String type) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String originalName = file.getOriginalFilename();
        String ext = getExtension(originalName).toLowerCase();
        long   size = file.getSize();

        // 后缀 + 大小校验
        validateFile(type, ext, size);

        // 按日期分目录存储（如：/2026/03/01/）
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFileName = IdUtil.getSnowflakeNextIdStr() + "." + ext;
        String relativePath = datePath + "/" + newFileName;
        // 将相对路径转为绝对路径，避免 JVM 工作目录不一致导致的写入位置偏差
        String fullDir = Paths.get(basePath, datePath).toAbsolutePath().toString();

        File dir = new File(fullDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException("创建上传目录失败，请检查磁盘权限");
        }

        File dest = Paths.get(fullDir, newFileName).toFile();
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败: " + e.getMessage());
        }

        return baseUrl + "/" + relativePath;
    }

    private void validateFile(String type, String ext, long size) {
        switch (type.toUpperCase()) {
            case "IMAGE" -> {
                if (!IMAGE_EXT.contains(ext)) {
                    throw new BusinessException("图片格式不支持，仅允许：" + IMAGE_EXT);
                }
                if (size > IMAGE_MAX_SIZE) {
                    throw new BusinessException("图片大小不能超过 20MB");
                }
            }
            case "VIDEO" -> {
                if (!VIDEO_EXT.contains(ext)) {
                    throw new BusinessException("视频格式不支持，仅允许：" + VIDEO_EXT);
                }
                if (size > VIDEO_MAX_SIZE) {
                    throw new BusinessException("视频大小不能超过 500MB");
                }
            }
            case "DOCUMENT" -> {
                if (!DOCUMENT_EXT.contains(ext)) {
                    throw new BusinessException("文献格式不支持，仅允许：" + DOCUMENT_EXT);
                }
                if (size > DOCUMENT_MAX_SIZE) {
                    throw new BusinessException("文献大小不能超过 50MB");
                }
            }
            default -> throw new BusinessException("未知资料类型：" + type);
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            throw new BusinessException("文件名格式错误，缺少后缀");
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}
