package com.college.campusconnect.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    // This gets the root folder of your project and adds "/uploads/" to it
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    public String storeFile(MultipartFile file) throws IOException {
        // 1. Create the directory if it doesn't exist
        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (!created && !directory.exists()) {
                throw new IOException("Could not create upload directory: " + UPLOAD_DIR);
            }
        }

        // 2. Generate a unique filename to prevent overwrites (e.g., "uuid_image.png")
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            originalFilename = "file_" + System.currentTimeMillis();
        }
        String fileName = UUID.randomUUID().toString() + "_" + originalFilename;

        // 3. Save the file to the file system
        Path filePath = Paths.get(UPLOAD_DIR + fileName);
        Files.write(filePath, file.getBytes());

        // 4. Return the access URL
        // This assumes your backend is running on localhost:8080
        return "http://localhost:8080/uploads/" + fileName;
    }
}