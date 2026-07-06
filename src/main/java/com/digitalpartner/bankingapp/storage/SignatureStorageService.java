package com.digitalpartner.bankingapp.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * Storage backend for client signature images. Implementations are selected
 * per Spring profile — local disk for dev/test, Cloudinary for render.
 */
public interface SignatureStorageService {

    /**
     * Uploads (or overwrites) the signature for a given client.
     */
    SignatureStorageResult upload(Long clientId, MultipartFile file) throws Exception;

    /**
     * Deletes a previously stored signature. Safe to call even if nothing
     * is actually stored (should no-op rather than throw).
     */
    void delete(SignatureStorageResult stored);
}
