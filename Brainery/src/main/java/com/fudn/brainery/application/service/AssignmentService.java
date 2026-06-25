package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.AssignmentRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AssignmentService {
    private final AssignmentRepository repository;
    public AssignmentService(AssignmentRepository repository) { this.repository = repository; }
    public List<AssignmentResponse> findLessonAssignments(String userEmail, UUID lessonId) { return repository.findLessonAssignments(userEmail, lessonId); }
    @Transactional public AssignmentResponse createAssignment(String instructorEmail, UUID lessonId, AssignmentRequest request) { return repository.createAssignment(instructorEmail, lessonId, request); }
    @Transactional public AssignmentResponse updateAssignment(String instructorEmail, UUID assignmentId, AssignmentRequest request) { return repository.updateAssignment(instructorEmail, assignmentId, request); }
    @Transactional public void deleteAssignment(String instructorEmail, UUID assignmentId) { repository.deleteAssignment(instructorEmail, assignmentId); }
    @Transactional public AssignmentResponse submitAssignment(String userEmail, UUID assignmentId, AssignmentSubmissionRequest request) { return repository.submitAssignment(userEmail, assignmentId, request); }
    public Page<AssignmentResponse> findAssignmentSubmissions(String instructorEmail, UUID assignmentId, Pageable pageable) { return repository.findAssignmentSubmissions(instructorEmail, assignmentId, pageable); }
    @Transactional public AssignmentResponse gradeSubmission(String instructorEmail, UUID submissionId, GradeSubmissionRequest request) { return repository.gradeSubmission(instructorEmail, submissionId, request); }
}
