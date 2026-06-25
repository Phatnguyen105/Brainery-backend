package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.AdminLookupService;
import com.fudn.brainery.presentation.request.LookupRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.LookupResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminLookupController extends BaseController {

    private final AdminLookupService adminLookupService;

    public AdminLookupController(AdminLookupService adminLookupService) {
        this.adminLookupService = adminLookupService;
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<LookupResponse>>> categories() {
        return ok(adminLookupService.categories());
    }

    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<LookupResponse>> createCategory(@Valid @RequestBody LookupRequest request) {
        return created(adminLookupService.createCategory(request));
    }

    @PutMapping("/categories/{categoryId}")
    public ResponseEntity<ApiResponse<LookupResponse>> updateCategory(
            @PathVariable UUID categoryId,
            @Valid @RequestBody LookupRequest request
    ) {
        return ok(adminLookupService.updateCategory(categoryId, request));
    }

    @DeleteMapping("/categories/{categoryId}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable UUID categoryId) {
        adminLookupService.deleteCategory(categoryId);
        return ok(null);
    }

    @GetMapping("/tags")
    public ResponseEntity<ApiResponse<List<LookupResponse>>> tags() {
        return ok(adminLookupService.tags());
    }

    @PostMapping("/tags")
    public ResponseEntity<ApiResponse<LookupResponse>> createTag(@Valid @RequestBody LookupRequest request) {
        return created(adminLookupService.createTag(request));
    }

    @PutMapping("/tags/{tagId}")
    public ResponseEntity<ApiResponse<LookupResponse>> updateTag(
            @PathVariable UUID tagId,
            @Valid @RequestBody LookupRequest request
    ) {
        return ok(adminLookupService.updateTag(tagId, request));
    }

    @DeleteMapping("/tags/{tagId}")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable UUID tagId) {
        adminLookupService.deleteTag(tagId);
        return ok(null);
    }
}
