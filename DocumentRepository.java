package com.filehandling.repository;

import com.filehandling.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    Document findByFileName(String fileName);
}
