package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.AdminCourseRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.CourseCreateRequest;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.request.CourseUpdateRequest;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseSectionResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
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
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminCourseRepositoryAdapter implements AdminCourseRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public AdminCourseRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public CourseDetailResponse createAdminCourse(CourseCreateRequest request) {
        UUID courseId = UUID.randomUUID();
        UUID instructorId = request.instructorId() == null ? findDefaultInstructorId() : request.instructorId();
        jdbcTemplate.update(
                """
                INSERT INTO courses (course_id, category_id, instructor_id, title, slug, description, level, price,
                                     course_image_url, preview_video_url, status, is_featured)
                VALUES (:courseId, :categoryId, :instructorId, :title, :slug, :description, :level, :price,
                        :courseImageUrl, :previewVideoUrl, :status, :isFeatured)
                """,
                new MapSqlParameterSource()
                        .addValue("courseId", courseId.toString())
                        .addValue("categoryId", request.categoryId().toString())
                        .addValue("instructorId", instructorId.toString())
                        .addValue("title", request.title())
                        .addValue("slug", request.slug())
                        .addValue("description", request.description())
                        .addValue("level", normalizeLevel(request.level()))
                        .addValue("price", request.price() == null ? BigDecimal.ZERO : request.price())
                        .addValue("courseImageUrl", request.courseImageUrl())
                        .addValue("previewVideoUrl", request.previewVideoUrl())
                        .addValue("status", normalizeStatus(request.status()))
                        .addValue("isFeatured", Boolean.TRUE.equals(request.isFeatured()))
        );
        return findAdminCourseDetail(courseId);
    }

    @Override
    public CourseDetailResponse updateAdminCourse(UUID courseId, CourseUpdateRequest request) {
        ensureCourseExists(courseId);
        jdbcTemplate.update(
                """
                UPDATE courses
                SET category_id = COALESCE(:categoryId, category_id),
                    instructor_id = COALESCE(:instructorId, instructor_id),
                    title = COALESCE(:title, title),
                    slug = COALESCE(:slug, slug),
                    description = COALESCE(:description, description),
                    level = COALESCE(:level, level),
                    price = COALESCE(:price, price),
                    course_image_url = COALESCE(:courseImageUrl, course_image_url),
                    preview_video_url = COALESCE(:previewVideoUrl, preview_video_url),
                    status = COALESCE(:status, status),
                    is_featured = COALESCE(:isFeatured, is_featured)
                WHERE course_id = :courseId
                """,
                new MapSqlParameterSource()
                        .addValue("courseId", courseId.toString())
                        .addValue("categoryId", request.categoryId() == null ? null : request.categoryId().toString())
                        .addValue("instructorId", request.instructorId() == null ? null : request.instructorId().toString())
                        .addValue("title", request.title())
                        .addValue("slug", request.slug())
                        .addValue("description", request.description())
                        .addValue("level", request.level() == null ? null : normalizeLevel(request.level()))
                        .addValue("price", request.price())
                        .addValue("courseImageUrl", request.courseImageUrl())
                        .addValue("previewVideoUrl", request.previewVideoUrl())
                        .addValue("status", request.status() == null ? null : normalizeStatus(request.status()))
                        .addValue("isFeatured", request.isFeatured())
        );
        return findAdminCourseDetail(courseId);
    }

    @Override
    public void archiveCourse(UUID courseId) {
        changeCourseStatus(courseId, "ARCHIVED");
    }

    @Override
    public CourseDetailResponse changeCourseStatus(UUID courseId, String status) {
        ensureCourseExists(courseId);
        jdbcTemplate.update(
                "UPDATE courses SET status = :status WHERE course_id = :courseId",
                new MapSqlParameterSource()
                        .addValue("courseId", courseId.toString())
                        .addValue("status", normalizeStatus(status))
        );
        return findAdminCourseDetail(courseId);
    }

    @Override
    public Page<CourseSummaryResponse> searchAdminCourses(CourseSearchRequest request, Pageable pageable) {
        Map<String, Object> params = new HashMap<>();
        String where = buildWhere(request, params);
        params.put("limit", pageable.getPageSize());
        params.put("offset", pageable.getOffset());

        String sql = """
                SELECT c.course_id, c.title, c.slug, c.level, c.price, c.course_image_url,
                       u.full_name AS instructor_name, c.average_rating, c.total_reviews, c.is_featured
                FROM courses c
                JOIN users u ON u.id = c.instructor_id
                %s
                ORDER BY c.created_at DESC
                LIMIT :limit OFFSET :offset
                """.formatted(where);
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM courses c " + where, params, Long.class);
        return new PageImpl<>(jdbcTemplate.query(sql, params, this::mapCourseSummary), pageable, total == null ? 0 : total);
    }

    private CourseDetailResponse findAdminCourseDetail(UUID courseId) {
        String sql = """
                SELECT course_id, category_id, instructor_id, title, slug, description, level, price,
                       course_image_url, preview_video_url, status, is_featured
                FROM courses
                WHERE course_id = :courseId
                """;
        List<CourseDetailResponse> results = jdbcTemplate.query(
                sql,
                Map.of("courseId", courseId.toString()),
                (rs, rowNum) -> new CourseDetailResponse(
                        UUID.fromString(rs.getString("course_id")),
                        UUID.fromString(rs.getString("category_id")),
                        UUID.fromString(rs.getString("instructor_id")),
                        rs.getString("title"),
                        rs.getString("slug"),
                        rs.getString("description"),
                        rs.getString("level"),
                        rs.getBigDecimal("price"),
                        rs.getString("course_image_url"),
                        rs.getString("preview_video_url"),
                        rs.getString("status"),
                        rs.getBoolean("is_featured"),
                        List.of(),
                        List.<CourseSectionResponse>of()
                )
        );
        if (results.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
        return results.getFirst();
    }

    private void ensureCourseExists(UUID courseId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM courses WHERE course_id = :courseId",
                Map.of("courseId", courseId.toString()),
                Integer.class
        );
        if (count == null || count == 0) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
    }

    private UUID findDefaultInstructorId() {
        List<String> ids = jdbcTemplate.queryForList(
                """
                SELECT u.id
                FROM users u
                JOIN user_roles ur ON ur.user_id = u.id
                JOIN roles r ON r.id = ur.role_id
                WHERE r.name IN ('INSTRUCTOR', 'ADMIN')
                ORDER BY FIELD(r.name, 'INSTRUCTOR', 'ADMIN'), u.created_at
                LIMIT 1
                """,
                Map.of(),
                String.class
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.user");
        }
        return UUID.fromString(ids.getFirst());
    }

    private String buildWhere(CourseSearchRequest request, Map<String, Object> params) {
        StringBuilder where = new StringBuilder("WHERE 1 = 1");
        if (request == null) {
            return where.toString();
        }
        if (request.keyword() != null && !request.keyword().isBlank()) {
            where.append(" AND (LOWER(c.title) LIKE :keyword OR LOWER(c.description) LIKE :keyword)");
            params.put("keyword", "%" + request.keyword().toLowerCase() + "%");
        }
        if (request.status() != null && !request.status().isBlank()) {
            where.append(" AND c.status = :status");
            params.put("status", normalizeStatus(request.status()));
        }
        if (request.categoryId() != null) {
            where.append(" AND c.category_id = :categoryId");
            params.put("categoryId", request.categoryId().toString());
        }
        if (request.instructorId() != null) {
            where.append(" AND c.instructor_id = :instructorId");
            params.put("instructorId", request.instructorId().toString());
        }
        return where.toString();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "Draft";
        }
        return switch (status.toUpperCase()) {
            case "PUBLISHED" -> "Published";
            case "ARCHIVED" -> "Archived";
            default -> "Draft";
        };
    }

    private String normalizeLevel(String level) {
        if (level == null || level.isBlank()) {
            return "Beginner";
        }
        return switch (level.toUpperCase()) {
            case "INTERMEDIATE" -> "Intermediate";
            case "ADVANCED" -> "Advanced";
            default -> "Beginner";
        };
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
}
