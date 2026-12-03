package com.fumidez.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {

    private final Path root;

    public LocalStorageService(@Value("${app.storage.local-root:storage}") String localRoot) {
        this.root = Path.of(localRoot).toAbsolutePath().normalize();
    }

    @Override
    public String store(String category, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "archivo" : file.getOriginalFilename());
        String extension = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0 && dot < original.length() - 1) {
            extension = original.substring(dot).replaceAll("[^A-Za-z0-9.]", "");
        }
        String safeCategory = category.replaceAll("[^A-Za-z0-9/_-]", "");
        String key = safeCategory + "/" + UUID.randomUUID() + extension;
        Path destination = resolveKey(key);
        try {
            Files.createDirectories(destination.getParent());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return key;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo almacenar el archivo", e);
        }
    }

    @Override
    public StoredObject load(String key, String contentType, String originalName) {
        Path path = resolveKey(key);
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Archivo no encontrado");
        }
        try {
            return new StoredObject(Files.newInputStream(path), Files.size(path), contentType, originalName);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo", e);
        }
    }

    @Override
    public void delete(String key) {
        if (key == null || key.isBlank()) return;
        try {
            Files.deleteIfExists(resolveKey(key));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo eliminar el archivo", e);
        }
    }

    private Path resolveKey(String key) {
        Path resolved = root.resolve(key).normalize();
        if (!resolved.startsWith(root)) {
            throw new IllegalArgumentException("Ruta de almacenamiento inválida");
        }
        return resolved;
    }
}
