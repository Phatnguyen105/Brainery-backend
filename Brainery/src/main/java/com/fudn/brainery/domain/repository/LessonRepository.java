package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
public interface LessonRepository {
    default LessonResponse createLesson(String instructorEmail, UUID sectionId, LessonRequest request) { return LessonResponse.fromRequest(UUID.randomUUID(), sectionId, request, true); }
    default LessonResponse updateLesson(String instructorEmail, UUID lessonId, LessonRequest request) { return LessonResponse.fromRequest(lessonId, null, request, true); }
    default void deleteLesson(String instructorEmail, UUID lessonId) { }
    default void reorderLessons(String instructorEmail, UUID sectionId, ReorderRequest request) { }
    default LessonResponse findLesson(String userEmail, UUID lessonId) { return LessonResponse.empty(lessonId); }
}