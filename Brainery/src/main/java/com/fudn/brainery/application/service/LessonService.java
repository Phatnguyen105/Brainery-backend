package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.LessonRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class LessonService {
    private final LessonRepository repository;
    public LessonService(LessonRepository repository) { this.repository = repository; }
    @Transactional public LessonResponse createLesson(String instructorEmail, UUID sectionId, LessonRequest request) { return repository.createLesson(instructorEmail, sectionId, request); }
    @Transactional public LessonResponse updateLesson(String instructorEmail, UUID lessonId, LessonRequest request) { return repository.updateLesson(instructorEmail, lessonId, request); }
    @Transactional public void deleteLesson(String instructorEmail, UUID lessonId) { repository.deleteLesson(instructorEmail, lessonId); }
    @Transactional public void reorderLessons(String instructorEmail, UUID sectionId, ReorderRequest request) { repository.reorderLessons(instructorEmail, sectionId, request); }
    public LessonResponse findLesson(String userEmail, UUID lessonId) { return repository.findLesson(userEmail, lessonId); }
}