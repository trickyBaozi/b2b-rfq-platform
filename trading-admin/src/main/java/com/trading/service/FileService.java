package com.trading.service;

import com.trading.entity.RfqAttachment;
import com.trading.exception.BusinessException;
import com.trading.mapper.RfqAttachmentMapper;
import com.trading.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private final RfqAttachmentMapper attachmentMapper;

    @Value("${file.upload.path:./uploads}")
    private String uploadBasePath;

    @Value("${file.upload.max-size:20971520}")
    private long maxSize;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "xls", "xlsx", "zip"
    );

    public RfqAttachment uploadFile(MultipartFile file, String businessType) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if (file.getSize() > maxSize) {
            throw new BusinessException("单个文件不能超过20MB");
        }

        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("不支持该文件格式，允许格式: " + String.join(", ", ALLOWED_EXTENSIONS));
        }

        // Create date-based subdirectory
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        Path uploadDir = Paths.get(uploadBasePath, dateDir);
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new BusinessException("创建上传目录失败");
        }

        // Save file with UUID name
        String storedName = UUID.randomUUID().toString() + "." + extension;
        Path filePath = uploadDir.resolve(storedName);
        try {
            file.transferTo(filePath.toFile());
        } catch (IOException e) {
            throw new BusinessException("文件保存失败: " + e.getMessage());
        }

        // Save attachment record
        RfqAttachment attachment = new RfqAttachment();
        attachment.setBusinessType(businessType);
        attachment.setBusinessId(0L); // Will be updated after business record is created
        attachment.setFileName(originalName);
        attachment.setFilePath(dateDir + "/" + storedName);
        attachment.setFileSize(file.getSize());
        attachment.setFileType(file.getContentType());
        attachment.setUploadUserId(SecurityUtils.getCurrentUserId());
        attachmentMapper.insert(attachment);

        return attachment;
    }

    public RfqAttachment getAttachment(Long id) {
        RfqAttachment attachment = attachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException("附件不存在");
        }
        return attachment;
    }

    public Path getAttachmentPath(RfqAttachment attachment) {
        return Paths.get(uploadBasePath, attachment.getFilePath());
    }
}
