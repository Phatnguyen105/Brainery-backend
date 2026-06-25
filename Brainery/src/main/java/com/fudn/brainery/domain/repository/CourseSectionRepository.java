package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
public interface CourseSectionRepository {
    default CourseSectionResponse createSection(String instructorEmail, UUID courseId, SectionRequest request) { return CourseSectionResponse.fromRequest(UUID.randomUUID(), courseId, request); }
    default CourseSectionResponse updateSection(String instructorEmail, UUID sectionId, SectionRequest request) { return CourseSectionResponse.fromRequest(sectionId, null, request); }
    default void deleteSection(String instructorEmail, UUID sectionId) { }
    default void reorderSections(String instructorEmail, UUID courseId, ReorderRequest request) { }
}