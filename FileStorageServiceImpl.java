package com.filehandling.service;

import com.filehandling.entity.Document;
import com.filehandling.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final DocumentRepository repository;

    public FileStorageServiceImpl(DocumentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Document storeFile(MultipartFile file) {

        try {
            //Validate File
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            //Create directory if not exist
            Path path = Paths.get(uploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            //Get file name
            String fileName = file.getOriginalFilename();
            if (fileName == null) {
                throw new RuntimeException("Invalid File Name");
            }

            //Save file
            Path filePath = path.resolve(fileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            //save metadata in database
            Document doc = Document.builder()
                    .fileName(fileName)
                    .fileType(file.getContentType())
                    .size(file.getSize())
                    .filePath(filePath.toString())
                    .build();
            return repository.save(doc);
        } catch (IOException e) {
            throw new RuntimeException("File upload fail: " + e.getMessage());
        }
    }

    @Override
    public Document getFile(Long id)  {
        return repository.findById(id).orElseThrow(()-> new RuntimeException("File not found with id" + id));
    }

    @Override
    public List<Document> getAllFiles() {
        return repository.findAll();
    }
}
