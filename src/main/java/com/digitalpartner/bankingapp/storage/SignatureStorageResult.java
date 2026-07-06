package com.digitalpartner.bankingapp.storage;

/**
 * @param url      Value to persist in Client.signatureUrl — a bare filename
 *                 for local-disk storage, or a full Cloudinary secure_url.
 * @param publicId Cloudinary public_id, needed to delete/overwrite the asset
 *                 later. Null for local-disk storage.
 */
public record SignatureStorageResult(String url, String publicId) {
}
