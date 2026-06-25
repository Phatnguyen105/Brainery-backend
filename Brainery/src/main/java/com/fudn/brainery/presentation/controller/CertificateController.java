package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.CertificateService;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CertificateResponse;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Certificate APIs for learners, public verification, and admin manual issuance. */
@RestController
@RequestMapping("/api")
public class CertificateController extends BaseController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/me/certificates")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> myCertificates(Principal principal) {
        return ok(certificateService.findMyCertificates(principal.getName()));
    }

    @GetMapping("/certificates/verify/{verificationCode}")
    public ResponseEntity<ApiResponse<CertificateResponse>> verify(@PathVariable String verificationCode) {
        return ok(certificateService.verifyCertificate(verificationCode));
    }

    @PostMapping("/admin/enrollments/{enrollmentId}/certificates")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CertificateResponse>> issue(Principal principal, @PathVariable UUID enrollmentId) {
        return created(certificateService.issueCertificate(principal.getName(), enrollmentId));
    }
}