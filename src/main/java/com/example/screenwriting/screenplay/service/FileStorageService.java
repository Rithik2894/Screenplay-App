package com.example.screenwriting.screenplay.service;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.screenwriting.screenplay.entity.FileEntity;
import com.example.screenwriting.screenplay.repository.FileRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class FileStorageService {

	
	
    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);
    private final FileRepository fileRepo;
    private final Path fileStorageLocation = Paths.get("uploads").toAbsolutePath().normalize();

    public FileStorageService(FileRepository fileRepo) throws IOException {
        this.fileRepo = fileRepo;
        Files.createDirectories(fileStorageLocation);
    }

    @Transactional
    public FileEntity storeFile(MultipartFile file) throws IOException {
        // 🔹 Validate filename before processing
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.isBlank()) {
            throw new IOException("Invalid file: Filename cannot be empty.");
        }

        String fileName = UUID.randomUUID().toString() + "_" + originalFileName;
        Path targetLocation = fileStorageLocation.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        logger.info("📂 File received: {}", fileName);

        if (file.getSize() > 10_000_000) {
            throw new IOException("❌ File size exceeds limit!");
        }

        logger.info("🔎 Checking if file exists in the database...");
        Optional<FileEntity> existingFile = fileRepo.findByFileName(fileName); // ✅ Corrected

        if (existingFile.isPresent()) {
            logger.info("✅ File found in database, updating...");
            FileEntity fileEntity = existingFile.get();
            fileEntity.setFileSize(file.getSize());
            fileRepo.save(fileEntity);
            logger.info("🛠 File updated: {}", fileEntity);
            return fileEntity;
        }

        logger.info("📌 File not found, inserting new file...");
        FileEntity fileEntity = new FileEntity();
        fileEntity.setId(UUID.randomUUID()); // ✅ Ensure ID is generated
        fileEntity.setFileName(fileName);
        fileEntity.setFilePath(targetLocation.toString());
        fileEntity.setFileType(file.getContentType());
        fileEntity.setFileSize(file.getSize());

        FileEntity savedFile = fileRepo.save(fileEntity);
        logger.info("✅ File saved successfully: {}", savedFile);
        
        return savedFile;
    }

    public Optional<FileEntity> getFile(UUID fileId) {
        return fileRepo.findById(fileId);
    }

    public void deleteFile(UUID fileId) {
        Optional<FileEntity> fileEntityOptional = fileRepo.findById(fileId);
        if (fileEntityOptional.isPresent()) {
            FileEntity fileEntity = fileEntityOptional.get();
            Path filePath = Paths.get(fileEntity.getFilePath());

            try {
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                } else {
                    System.out.println("OOPS!! - File does not exist on disk: " + filePath);
                }
                fileRepo.deleteById(fileId);
            } catch (IOException e) {
                throw new RuntimeException("Error deleting file: " + filePath, e);
            }
        } else {
            throw new RuntimeException("File record not found in database for ID: " + fileId);
        }
    }
}
