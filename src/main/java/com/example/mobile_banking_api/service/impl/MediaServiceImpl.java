package com.example.mobile_banking_api.service.impl;

import com.example.mobile_banking_api.domain.Media;
import com.example.mobile_banking_api.dto.MediaResponse;
import com.example.mobile_banking_api.repository.MediaRepository;
import com.example.mobile_banking_api.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    @Value("${media.base-uri}")
    private String baseUri;

    @Value("${media.server-path}")
    private String serverPath;
    private final MediaRepository mediaRepository;


    @Override
    public MediaResponse upload(MultipartFile file) {

        String name = UUID.randomUUID().toString();

        //Find last index of Dot(.)
        int lastIndex = Objects.requireNonNull(file.getOriginalFilename()).lastIndexOf('.');

        //find extension
        String extension = file.getOriginalFilename().substring(lastIndex + 1);
        //Create path object
        Path path = Paths.get(serverPath + String.format("%s.%s", name, extension));

        try {
            Files.copy(file.getInputStream(),path);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Meida Upload Failed");
        }

        Media media = new Media();
        media.setName(name);
        media.setExtension(extension);
        media.setMimeTypeFile(file.getContentType());
        media.setIsDeleted(false);

        mediaRepository.save(media);

        return MediaResponse.builder()
                .name(media.getName())
                .mimeType(media.getMimeTypeFile())
                .size(file.getSize())
                .uri(baseUri + String.format("%s.%s", name, extension))
                .build();
    }
    @Override
    public List<MediaResponse> uploadMultiple(MultipartFile[] files) {
        List<MediaResponse> responses = new ArrayList<>();

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                responses.add(upload(file));
            }
        }

        return responses;
    }


    private String extractName(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex != -1 ? fileName.substring(0, dotIndex) : fileName;
    }

    private String extractExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex != -1 ? fileName.substring(dotIndex + 1) : "";
    }

    public void deleteByFileName(String fileName) {
        Media media = mediaRepository.findByNameAndExtension(
                extractName(fileName),
                extractExtension(fileName)
        ).orElseThrow(() -> new RuntimeException("Media not found"));

        // Option 1: mark as deleted (soft delete)
        media.setIsDeleted(true);
        mediaRepository.save(media);

        // Option 2: physical delete file (optional)
        Path filePath = Paths.get(serverPath + fileName);
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file", e);
        }


    }




}
