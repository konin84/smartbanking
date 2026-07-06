package com.digitalpartner.bankingapp.storage;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Service
@Profile("render")
public class CloudinarySignatureStorageService implements SignatureStorageService {

    private final Cloudinary cloudinary;

    public CloudinarySignatureStorageService(@Value("${cloudinary.url}") String cloudinaryUrl) {
        this.cloudinary = new Cloudinary(cloudinaryUrl);
    }

    @Override
    @SuppressWarnings("unchecked")
    public SignatureStorageResult upload(Long clientId, MultipartFile file) throws Exception {
        String publicId = "signatures/client_" + clientId;

        Map<String, Object> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                "public_id", publicId,
                "overwrite", true,
                "folder", "smartbanking",
                "resource_type", "image"
        ));

        return new SignatureStorageResult((String) result.get("secure_url"), (String) result.get("public_id"));
    }

    @Override
    public void delete(SignatureStorageResult stored) {
        if (stored == null || stored.publicId() == null) {
            return;
        }
        try {
            cloudinary.uploader().destroy(stored.publicId(), ObjectUtils.emptyMap());
        } catch (Exception ignored) {
            // Matches previous behavior: deletion failures are non-fatal.
        }
    }
}
