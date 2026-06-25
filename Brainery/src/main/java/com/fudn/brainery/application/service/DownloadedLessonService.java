package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.DownloadedLessonRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class DownloadedLessonService {
    private final DownloadedLessonRepository repository;
    public DownloadedLessonService(DownloadedLessonRepository repository) { this.repository = repository; }
    public List<DownloadedLessonResponse> findDownloadedLessons(String userEmail, String deviceId) { return repository.findDownloadedLessons(userEmail, deviceId); }
    @Transactional public DownloadedLessonResponse createDownloadedLesson(String userEmail, DownloadedLessonRequest request) { return repository.createDownloadedLesson(userEmail, request); }
    @Transactional public DownloadedLessonResponse removeDownloadedLesson(String userEmail, UUID downloadId) { return repository.removeDownloadedLesson(userEmail, downloadId); }
}
