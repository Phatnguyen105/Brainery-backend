package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.repository.LearningRepository;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import com.fudn.brainery.presentation.response.EnrollmentStatusResponse;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LearningRepositoryAdapter implements LearningRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public LearningRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Page<CourseSummaryResponse> findMyEnrollments(String userEmail, Pageable pageable) {
        Map<String, Object> params = new HashMap<>();
        params.put("email", userEmail);
        params.put("limit", pageable.getPageSize());
        params.put("offset", pageable.getOffset());

        String from = """
                FROM enrollments e
                JOIN users learner ON learner.id = e.user_id
                JOIN courses c ON c.course_id = e.course_id
                JOIN users instructor ON instructor.id = c.instructor_id
                WHERE learner.email = :email AND c.deleted_at IS NULL
                """;
        String sql = """
                SELECT c.course_id, c.title, c.slug, c.level, c.price, c.course_image_url,
                       instructor.full_name AS instructor_name, c.average_rating, c.total_reviews, c.is_featured
                %s
                ORDER BY e.last_accessed_at DESC, e.enrolled_at DESC
                LIMIT :limit OFFSET :offset
                """.formatted(from);
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) " + from, params, Long.class);
        return new PageImpl<>(jdbcTemplate.query(sql, params, this::mapCourseSummary), pageable, total == null ? 0 : total);
    }

    @Override
    public EnrollmentStatusResponse findMyEnrollment(String userEmail, UUID courseId) {
        String sql = """
                SELECT e.course_id, e.learning_status, e.progress, e.enrolled_at, e.completed_at
                FROM enrollments e
                JOIN users u ON u.id = e.user_id
                WHERE u.email = :email AND e.course_id = :courseId
                """;
        List<EnrollmentStatusResponse> results = jdbcTemplate.query(
                sql,
                Map.of("email", userEmail, "courseId", courseId.toString()),
                (rs, rowNum) -> new EnrollmentStatusResponse(
                        UUID.fromString(rs.getString("course_id")),
                        normalizeStatus(rs.getString("learning_status")),
                        rs.getBigDecimal("progress") == null ? BigDecimal.ZERO : rs.getBigDecimal("progress"),
                        rs.getTimestamp("enrolled_at") == null ? null : rs.getTimestamp("enrolled_at").toLocalDateTime(),
                        rs.getTimestamp("completed_at") == null ? null : rs.getTimestamp("completed_at").toLocalDateTime()
                )
        );
        return results.isEmpty() ? EnrollmentStatusResponse.empty(courseId) : results.getFirst();
    }

    private CourseSummaryResponse mapCourseSummary(ResultSet rs, int rowNum) throws SQLException {
        return new CourseSummaryResponse(
                UUID.fromString(rs.getString("course_id")),
                rs.getString("title"),
                rs.getString("slug"),
                rs.getString("level"),
                rs.getBigDecimal("price") == null ? BigDecimal.ZERO : rs.getBigDecimal("price"),
                rs.getString("course_image_url"),
                rs.getString("instructor_name"),
                rs.getBigDecimal("average_rating") == null ? BigDecimal.ZERO : rs.getBigDecimal("average_rating"),
                rs.getLong("total_reviews"),
                rs.getBoolean("is_featured")
        );
    }

    private String normalizeStatus(String status) {
        if ("Completed".equalsIgnoreCase(status)) return "COMPLETED";
        if ("Dropped".equalsIgnoreCase(status)) return "CANCELLED";
        if (status == null) return null;
        return "ACTIVE";
    }
}
