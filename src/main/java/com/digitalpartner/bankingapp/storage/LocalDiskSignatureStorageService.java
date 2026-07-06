package com.digitalpartner.bankingapp.storage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Profile("!render")
public class LocalDiskSignatureStorageService implements SignatureStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public SignatureStorageResult upload(Long clientId, MultipartFile file) throws Exception {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = "signature_" + clientId + "_" + System.currentTimeMillis() + ".png";
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return new SignatureStorageResult(fileName, null);
    }

    @Override
    public void delete(SignatureStorageResult stored) {
        if (stored == null || stored.url() == null) {
            return;
        }
        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.deleteIfExists(uploadPath.resolve(stored.url()));
        } catch (Exception ignored) {
            // Matches previous behavior: deletion failures are non-fatal.
        }
    }
}
