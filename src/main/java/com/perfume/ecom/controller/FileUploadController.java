package com.perfume.ecom.controller;

import com.perfume.ecom.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class FileUploadController {

    private final FileStorageService fileStorageService;

    @PostMapping
    public ResponseEntity<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        String stored = fileStorageService.storeFile(file);

        String fileDownloadUri = (stored.startsWith("http://") || stored.startsWith("https://"))
                ? stored
                : "/uploads/" + stored;

        Map<String, String> response = new HashMap<>();
        response.put("fileName", stored);
        response.put("fileUrl", fileDownloadUri);

        return ResponseEntity.ok(response);
    }
}
