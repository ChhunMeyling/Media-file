package com.example.mobile_banking_api.controller;

import com.example.mobile_banking_api.domain.Media;
import com.example.mobile_banking_api.dto.MediaResponse;
import com.example.mobile_banking_api.repository.MediaRepository;
import com.example.mobile_banking_api.service.MediaService;
import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/medias")
@RequiredArgsConstructor
public class MediaController {

    private final MediaService mediaService;

    @Value("${media.server-path}")
    private String serverPath;
    private final MediaRepository mediaRepository;


    @PostMapping
    public MediaResponse upload(@RequestPart MultipartFile file) {
    return mediaService.upload(file);
    }
    @PostMapping("/upload/multiple")
    public ResponseEntity<List<MediaResponse>> uploadMultipleFiles(
            @RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No files uploaded.");
        }

        return ResponseEntity.ok(mediaService.uploadMultiple(files));
    }
    @GetMapping("/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(serverPath).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found: " + filename);
            }

            return ResponseEntity.ok()
                    .contentType(MediaTypeFactory.getMediaType(resource)
                            .orElse(MediaType.APPLICATION_OCTET_STREAM))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (MalformedURLException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Invalid file path: " + filename, e
            );
        }
    }
    @DeleteMapping("/delete/{filename}")
    public ResponseEntity<?> deleteMediaByFilename(@PathVariable String filename) {
        String name = extractName(filename);         // without extension
        String extension = extractExtension(filename); // just extension

        Optional<Media> mediaOptional = mediaRepository.findByNameAndExtension(name, extension);

        if (mediaOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Media file not found: " + filename);
        }

        Media media = mediaOptional.get();
        media.setIsDeleted(true);
        mediaRepository.save(media);

        return ResponseEntity.ok("Media deleted: " + filename);
    }

    private String extractName(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex != -1 ? fileName.substring(0, dotIndex) : fileName;
    }

    private String extractExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex != -1 ? fileName.substring(dotIndex + 1) : "";
    }

}
