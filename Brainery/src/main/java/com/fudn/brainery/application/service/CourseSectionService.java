package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.CourseSectionRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CourseSectionService {
    private final CourseSectionRepository repository;
    public CourseSectionService(CourseSectionRepository repository) { this.repository = repository; }
    @Transactional public CourseSectionResponse createSection(String instructorEmail, UUID courseId, SectionRequest request) { return repository.createSection(instructorEmail, courseId, request); }
    @Transactional public CourseSectionResponse updateSection(String instructorEmail, UUID sectionId, SectionRequest request) { return repository.updateSection(instructorEmail, sectionId, request); }
    @Transactional public void deleteSection(String instructorEmail, UUID sectionId) { repository.deleteSection(instructorEmail, sectionId); }
    @Transactional public void reorderSections(String instructorEmail, UUID courseId, ReorderRequest request) { repository.reorderSections(instructorEmail, courseId, request); }
}