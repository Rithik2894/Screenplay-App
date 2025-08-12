package com.example.screenwriting.screenplay.repository;

import com.example.screenwriting.screenplay.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, UUID> {

	Optional<FileEntity> findByFileName(String fileName);
}
