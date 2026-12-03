package com.ordermgmt.order_mgmt.services.impl;

import com.ordermgmt.order_mgmt.services.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;


@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;


    @Override
    public String store(MultipartFile file, String folder) {

        // 1. Check whether the file is empty
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // 2. Validate file type
        String contentType = file.getContentType();

        String extension = switch (contentType == null ? "" : contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            default -> throw new IllegalArgumentException("Unsupported file type");
        };

        try {

            // 3. Create a unique file name
            String fileName = UUID.randomUUID() + extension;

            // 4. Create the folder path
            Path folderPath = Paths.get(uploadDir, folder);

            Files.createDirectories(folderPath);

            // 5. Create the complete file path
            Path filePath = folderPath.resolve(fileName);

            // 6. Save the uploaded file
            Files.copy(file.getInputStream(), filePath);

            // 7. Return the relative path
            return Paths.get(folder, fileName)
                    .toString()
                    .replace("\\", "/");

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }


    @Override
    public void delete(String filePath) {

        try {

            // 1. Get the full path
            Path rootPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Path targetPath = rootPath.resolve(filePath)
                    .normalize();

            // 2. Prevent deleting files outside upload directory
            if (!targetPath.startsWith(rootPath)) {
                throw new IllegalArgumentException("Invalid file path");
            }

            // 3. Delete the file
            Files.deleteIfExists(targetPath);

        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file", e);
        }
    }

}
