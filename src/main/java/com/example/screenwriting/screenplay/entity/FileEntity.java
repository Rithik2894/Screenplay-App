package com.example.screenwriting.screenplay.entity;

import jakarta.persistence.*;
import java.util.UUID;



@Entity
@Table(name = "uploaded_files")
public class FileEntity {

    @Id
    private UUID id;  // Unique identifier for each file

    @Column(unique = true, nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileType;

    @Column(nullable = false)
    private String filePath; // Location where the file is stored
    
    @Column(nullable = false)
    private Long fileSize;

    public FileEntity() {
        this.id = UUID.randomUUID(); // Ensure ID is always generated
    }

    public FileEntity(String fileName, String fileType, String filePath, Long fileSize) {
        this.id = UUID.randomUUID(); // Ensure ID is always generated
        this.fileName = fileName;
        this.fileType = fileType;
        this.filePath = filePath;
        this.fileSize = fileSize;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    @Override
    public String toString() {
        return "FileEntity{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", fileType='" + fileType + '\'' +
                ", filePath='" + filePath + '\'' +
                ", fileSize=" + fileSize +
                '}';
    }
}
