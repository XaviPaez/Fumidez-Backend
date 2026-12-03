package com.fumidez.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    String store(String category, MultipartFile file);
    StoredObject load(String key, String contentType, String originalName);
    void delete(String key);
}
