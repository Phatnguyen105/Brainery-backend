package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.model.Enrollment;
import com.fudn.brainery.domain.repository.EnrollmentRepository;
import com.fudn.brainery.domain.enumtype.EnrollmentStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Provides persistence operations for course enrollments.
 */
@Repository
public class EnrollmentRepositoryAdapter implements EnrollmentRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public EnrollmentRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Enrollment> findByUserIdAndCourseId(UUID userId, UUID courseId) {
        String sql = """
                SELECT enrollment_id, user_id, course_id, progress, enrolled_at, learning_status
                FROM enrollments
                WHERE user_id = :userId AND course_id = :courseId
                """;
        List<Enrollment> results = jdbcTemplate.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("userId", userId.toString())
                        .addValue("courseId", courseId.toString()),
                this::mapEnrollment
        );
        return results.stream().findFirst();
    }

    @Override
    public Enrollment save(Enrollment enrollment) {
        jdbcTemplate.update(
                """
                INSERT INTO enrollments (enrollment_id, user_id, course_id, progress, enrolled_at, learning_status)
                VALUES (:id, :userId, :courseId, :progress, :enrolledAt, 'Learning')
                """,
                new MapSqlParameterSource()
                        .addValue("id", enrollment.getId().toString())
                        .addValue("userId", enrollment.getUserId().toString())
                        .addValue("courseId", enrollment.getCourseId().toString())
                        .addValue("progress", enrollment.getProgress())
                        .addValue("enrolledAt", enrollment.getEnrolledAt())
        );
        jdbcTemplate.update(
                "UPDATE courses SET total_students = total_students + 1 WHERE course_id = :courseId",
                Map.of("courseId", enrollment.getCourseId().toString())
        );
        return findByUserIdAndCourseId(enrollment.getUserId(), enrollment.getCourseId()).orElse(enrollment);
    }

    private Enrollment mapEnrollment(ResultSet rs, int rowNum) throws SQLException {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(UUID.fromString(rs.getString("enrollment_id")));
        enrollment.setUserId(UUID.fromString(rs.getString("user_id")));
        enrollment.setCourseId(UUID.fromString(rs.getString("course_id")));
        enrollment.setProgress(rs.getBigDecimal("progress"));
        enrollment.setEnrolledAt(rs.getTimestamp("enrolled_at").toLocalDateTime());
        enrollment.setStatus(mapStatus(rs.getString("learning_status")));
        return enrollment;
    }

    private EnrollmentStatus mapStatus(String status) {
        if ("Completed".equalsIgnoreCase(status)) {
            return EnrollmentStatus.COMPLETED;
        }
        if ("Dropped".equalsIgnoreCase(status)) {
            return EnrollmentStatus.CANCELLED;
        }
        return EnrollmentStatus.ACTIVE;
    }
}
