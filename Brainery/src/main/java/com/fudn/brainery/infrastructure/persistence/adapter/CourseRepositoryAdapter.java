package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.model.CourseEnrollmentInfo;
import com.fudn.brainery.domain.repository.CourseRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Provides the Spring bean for course enrollment lookups.
 * Replace the placeholder with a JPA-backed implementation when the courses module is added.
 */
@Repository
public class CourseRepositoryAdapter implements CourseRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CourseRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<CourseEnrollmentInfo> findEnrollmentInfoById(UUID courseId) {
        String sql = """
                SELECT course_id, status, price
                FROM courses
                WHERE course_id = :courseId AND deleted_at IS NULL
                """;
        List<CourseEnrollmentInfo> results = jdbcTemplate.query(
                sql,
                Map.of("courseId", courseId.toString()),
                (rs, rowNum) -> {
                    CourseEnrollmentInfo info = new CourseEnrollmentInfo();
                    info.setId(UUID.fromString(rs.getString("course_id")));
                    info.setPublished("Published".equalsIgnoreCase(rs.getString("status")));
                    info.setPrice(rs.getBigDecimal("price"));
                    return info;
                }
        );
        return results.stream().findFirst();
    }
}
