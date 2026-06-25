package com.fudn.brainery.application.service;

import com.fudn.brainery.domain.repository.CertificateRepository;
import com.fudn.brainery.presentation.response.CertificateResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CertificateService {

    private final CertificateRepository repository;
    private final AuditLogService auditLogService;

    public CertificateService(CertificateRepository repository, AuditLogService auditLogService) {
        this.repository = repository;
        this.auditLogService = auditLogService;
    }

    public List<CertificateResponse> findMyCertificates(String userEmail) {
        return repository.findMyCertificates(userEmail);
    }

    public CertificateResponse verifyCertificate(String verificationCode) {
        return repository.verifyCertificate(verificationCode);
    }

    @Transactional
    public CertificateResponse issueCertificate(String actorEmail, UUID enrollmentId) {
        CertificateResponse response = repository.issueCertificate(enrollmentId);
        auditLogService.record(actorEmail, null, "CERTIFICATE_ISSUE", "Enrollment", enrollmentId.toString(), "Admin issued certificate");
        return response;
    }
}