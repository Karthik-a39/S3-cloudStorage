package com.karthi.S3FileManager.controller;

import java.io.IOException;

import com.karthi.S3FileManager.services.FileService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;


@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        String key = fileService.uploadFile(file);

        return ResponseEntity.ok(
                "File uploaded successfully. S3 Key: " + key
        );
    }

    @GetMapping("/download/{key}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String key) {
        ResponseBytes<GetObjectResponse> obj = fileService.downloadFile(key);

        // strip the UUID prefix (36 chars + "-") so the user gets the original name
        String filename = key.length() > 37 ? key.substring(37) : key;

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF) // or MediaType.APPLICATION_OCTET_STREAM for any file type
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(obj.asByteArray());
    }
    @GetMapping("/presigned-url/{key}")
    public ResponseEntity<String> generateUrl(
            @PathVariable String key
    ) {

        String url = fileService.generatePreSignedUrl(key);

        return ResponseEntity.ok(url);
    }

    @DeleteMapping("/delete/{key}")
    public ResponseEntity<String> deleteFile(
            @PathVariable String key) {

        fileService.deleteFile(key);

        return ResponseEntity.ok("File deleted successfully");
    }


    @PutMapping("/update/{key}")
    public String updatefile(@PathVariable String key,MultipartFile file) throws IOException{

        fileService.upadateFile(key,file);

        return "FIle is updated with S3 Key: "+key;
    }
}