package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.DownloadedLessonService;
import com.fudn.brainery.presentation.request.DownloadedLessonRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.DownloadedLessonResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Offline downloaded lesson APIs scoped to user and device.
 */
@RestController
@RequestMapping("/api/me/downloaded-lessons")
@PreAuthorize("hasRole('STUDENT')")
public class DownloadedLessonController extends BaseController {

    private final DownloadedLessonService downloadedLessonService;

    public DownloadedLessonController(DownloadedLessonService downloadedLessonService) {
        this.downloadedLessonService = downloadedLessonService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DownloadedLessonResponse>>> list(Principal principal, @RequestParam(required = false) String deviceId) {
        return ok(downloadedLessonService.findDownloadedLessons(principal.getName(), deviceId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DownloadedLessonResponse>> create(Principal principal, @Valid @RequestBody DownloadedLessonRequest request) {
        return created(downloadedLessonService.createDownloadedLesson(principal.getName(), request));
    }

    @PatchMapping("/{downloadId}/remove")
    public ResponseEntity<ApiResponse<DownloadedLessonResponse>> remove(Principal principal, @PathVariable UUID downloadId) {
        return ok(downloadedLessonService.removeDownloadedLesson(principal.getName(), downloadId));
    }
}
