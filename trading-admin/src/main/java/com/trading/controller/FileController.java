package com.trading.controller;

import com.trading.entity.RfqAttachment;
import com.trading.service.FileService;
import com.trading.vo.ApiResponse;
import com.trading.vo.AttachmentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/v1/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ApiResponse<AttachmentVO> upload(@RequestParam("file") MultipartFile file,
                                             @RequestParam(value = "businessType", defaultValue = "RFQ") String businessType) {
        RfqAttachment attachment = fileService.uploadFile(file, businessType);
        AttachmentVO vo = new AttachmentVO();
        vo.setId(attachment.getId());
        vo.setFileName(attachment.getFileName());
        vo.setFilePath(attachment.getFilePath());
        vo.setFileSize(attachment.getFileSize());
        vo.setFileType(attachment.getFileType());
        return ApiResponse.success(vo);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        RfqAttachment attachment = fileService.getAttachment(id);
        Resource resource = new FileSystemResource(fileService.getAttachmentPath(attachment));

        String encodedName = URLEncoder.encode(attachment.getFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedName)
                .body(resource);
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<Resource> preview(@PathVariable Long id) {
        RfqAttachment attachment = fileService.getAttachment(id);
        Resource resource = new FileSystemResource(fileService.getAttachmentPath(attachment));

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (attachment.getFileType() != null) {
            try {
                mediaType = MediaType.parseMediaType(attachment.getFileType());
            } catch (Exception ignored) {}
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(resource);
    }
}
