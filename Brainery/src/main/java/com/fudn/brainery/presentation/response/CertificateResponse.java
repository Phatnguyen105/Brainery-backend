package com.fudn.brainery.presentation.response;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for issued and verified certificates.
 */
public record CertificateResponse(UUID id, UUID enrollmentId, String verificationCode, Boolean valid, LocalDateTime issuedAt) {
    public static CertificateResponse verify(String verificationCode) {
        return new CertificateResponse(null, null, verificationCode, false, null);
    }

    public static CertificateResponse issue(UUID enrollmentId) {
        return new CertificateResponse(UUID.randomUUID(), enrollmentId, UUID.randomUUID().toString(), true, LocalDateTime.now());
    }
}
