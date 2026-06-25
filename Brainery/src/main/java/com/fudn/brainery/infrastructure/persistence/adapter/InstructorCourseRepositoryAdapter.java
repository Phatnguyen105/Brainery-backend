package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.InstructorCourseRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.CourseCreateRequest;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.request.CourseUpdateRequest;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InstructorCourseRepositoryAdapter implements InstructorCourseRepository {

    private final AdminCourseRepositoryAdapter adminCourseRepositoryAdapter;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public InstructorCourseRepositoryAdapter(
            AdminCourseRepositoryAdapter adminCourseRepositoryAdapter,
            NamedParameterJdbcTemplate jdbcTemplate,
            MessageResolver messageResolver
    ) {
        this.adminCourseRepositoryAdapter = adminCourseRepositoryAdapter;
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public Page<CourseSummaryResponse> searchInstructorCourses(String instructorEmail, Pageable pageable) {
        UUID instructorId = findInstructorId(instructorEmail);
        CourseSearchRequest request = new CourseSearchRequest(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                instructorId,
                null
        );
        return adminCourseRepositoryAdapter.searchAdminCourses(request, pageable);
    }

    @Override
    public CourseDetailResponse createInstructorCourse(String instructorEmail, CourseCreateRequest request) {
        UUID instructorId = findInstructorId(instructorEmail);
        CourseCreateRequest scopedRequest = new CourseCreateRequest(
                request.categoryId(),
                instructorId,
                request.title(),
                request.slug(),
                request.description(),
                request.level(),
                request.price(),
                request.courseImageUrl(),
                request.previewVideoUrl(),
                request.status(),
                request.isFeatured()
        );
        return adminCourseRepositoryAdapter.createAdminCourse(scopedRequest);
    }

    @Override
    public CourseDetailResponse updateInstructorCourse(String instructorEmail, UUID courseId, CourseUpdateRequest request) {
        UUID instructorId = findInstructorId(instructorEmail);
        ensureOwnCourse(courseId, instructorId);
        CourseUpdateRequest scopedRequest = new CourseUpdateRequest(
                request.categoryId(),
                instructorId,
                request.title(),
                request.slug(),
                request.description(),
                request.level(),
                request.price(),
                request.courseImageUrl(),
                request.previewVideoUrl(),
                request.status(),
                request.isFeatured()
        );
        return adminCourseRepositoryAdapter.updateAdminCourse(courseId, scopedRequest);
    }

    @Override
    public void archiveInstructorCourse(String instructorEmail, UUID courseId) {
        UUID instructorId = findInstructorId(instructorEmail);
        ensureOwnCourse(courseId, instructorId);
        adminCourseRepositoryAdapter.archiveCourse(courseId);
    }

    private UUID findInstructorId(String email) {
        return jdbcTemplate.queryForList(
                """
                SELECT u.id
                FROM users u
                JOIN user_roles ur ON ur.user_id = u.id
                JOIN roles r ON r.id = ur.role_id
                WHERE u.email = :email
                  AND r.name = 'INSTRUCTOR'
                LIMIT 1
                """,
                Map.of("email", email),
                String.class
        ).stream()
                .findFirst()
                .map(UUID::fromString)
                .orElseThrow(() -> new NotFoundException(messageResolver, "not_found.user"));
    }

    private void ensureOwnCourse(UUID courseId, UUID instructorId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM courses
                WHERE course_id = :courseId
                  AND instructor_id = :instructorId
                """,
                Map.of(
                        "courseId", courseId.toString(),
                        "instructorId", instructorId.toString()
                ),
                Integer.class
        );
        if (count == null || count == 0) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
    }
}
