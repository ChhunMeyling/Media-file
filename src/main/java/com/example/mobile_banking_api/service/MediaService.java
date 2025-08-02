package com.example.mobile_banking_api.service;

import com.example.mobile_banking_api.dto.MediaResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaService
{

    /**
     * Upload single file
     * @param file from HTTP request
     * @return MediaResponse
     */
    MediaResponse upload(MultipartFile file);
    List<MediaResponse> uploadMultiple(MultipartFile[] files);
    void deleteByFileName(String fileName);
}
