package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.CommentRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CommentService {
    private final CommentRepository repository;
    public CommentService(CommentRepository repository) { this.repository = repository; }
    public Page<CommentResponse> findLessonComments(UUID lessonId, Pageable pageable) { return repository.findLessonComments(lessonId, pageable); }
    @Transactional public CommentResponse createComment(String userEmail, UUID lessonId, CommentRequest request) { return repository.createComment(userEmail, lessonId, request); }
    @Transactional public CommentResponse updateComment(String userEmail, UUID commentId, CommentRequest request) { return repository.updateComment(userEmail, commentId, request); }
    @Transactional public void deleteComment(String userEmail, UUID commentId) { repository.deleteComment(userEmail, commentId); }
    @Transactional public CommentResponse pinComment(String instructorEmail, UUID commentId) { return repository.pinComment(instructorEmail, commentId); }
}
