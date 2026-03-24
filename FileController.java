package com.filehandling.controller;

import com.filehandling.entity.Document;
import com.filehandling.service.FileStorageService;
import com.filehandling.service.PdfService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api")
public class FileController {

    private final FileStorageService service;
    private final PdfService pdfService;

    public FileController(FileStorageService service, PdfService pdfService) {
        this.service = service;
        this.pdfService = pdfService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Document> uploadFile(@RequestParam("File")MultipartFile file) {
        try {
            Document saveDoc = service.storeFile(file);
            return ResponseEntity.status(HttpStatus.CREATED).body(saveDoc);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadFile(@PathVariable Long id) {

        try {
            Document doc = service.getFile(id);

            Path path = Paths.get(doc.getFilePath());
            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename= " + doc.getFileName())
                    .contentType(MediaType.parseMediaType(doc.getFileType()))
                    .contentLength(doc.getSize())
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound()
                    .build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Document>> getAllFiles(){
        return ResponseEntity.ok(service.getAllFiles());
    }

    @GetMapping("/pdf")
    public String createPDF(){
        pdfService.generatePDF("Hello PDF", "sample.pdf");
        return "PDF Generated";
    }
}
