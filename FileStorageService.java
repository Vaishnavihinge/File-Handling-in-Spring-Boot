package com.filehandling.service;

import com.filehandling.entity.Document;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileStorageService {

    Document storeFile(MultipartFile file) throws Exception;

    Document getFile(Long id) throws Exception;

    List<Document> getAllFiles();
}
