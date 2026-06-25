package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.repository.CourseCatalogRepository;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseSectionResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import com.fudn.brainery.presentation.response.LessonResponse;
import com.fudn.brainery.presentation.response.LookupResponse;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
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
public class CourseCatalogRepositoryAdapter implements CourseCatalogRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CourseCatalogRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Page<CourseSummaryResponse> searchPublishedCourses(CourseSearchRequest request, Pageable pageable) {
        Map<String, Object> params = new HashMap<>();
        String where = buildCourseWhere(request, params, false);
        String orderBy = buildOrderBy(request == null ? null : request.sort());

        params.put("limit", pageable.getPageSize());
        params.put("offset", pageable.getOffset());

        String sql = """
                SELECT c.course_id, c.title, c.slug, c.level, c.price, c.course_image_url,
                       u.full_name AS instructor_name, c.average_rating, c.total_reviews, c.is_featured
                FROM courses c
                JOIN users u ON u.id = c.instructor_id
                %s
                %s
                LIMIT :limit OFFSET :offset
                """.formatted(where, orderBy);

        String countSql = "SELECT COUNT(*) FROM courses c " + where;
        Long total = jdbcTemplate.queryForObject(countSql, params, Long.class);
        List<CourseSummaryResponse> courses = jdbcTemplate.query(sql, params, this::mapCourseSummary);

        return new PageImpl<>(courses, pageable, total == null ? 0 : total);
    }

    @Override
    public CourseDetailResponse findCourseDetail(UUID courseId) {
        MapSqlParameterSource params = new MapSqlParameterSource("courseId", courseId.toString());
        String sql = """
                SELECT c.course_id, c.category_id, c.instructor_id, c.title, c.slug, c.description,
                       c.level, c.price, c.course_image_url, c.preview_video_url, c.status, c.is_featured
                FROM courses c
                WHERE c.course_id = :courseId AND c.status = 'Published' AND c.deleted_at IS NULL
                """;

        List<CourseDetailResponse> results = jdbcTemplate.query(sql, params, (rs, rowNum) -> new CourseDetailResponse(
                uuid(rs, "course_id"),
                uuid(rs, "category_id"),
                uuid(rs, "instructor_id"),
                rs.getString("title"),
                rs.getString("slug"),
                rs.getString("description"),
                rs.getString("level"),
                rs.getBigDecimal("price"),
                rs.getString("course_image_url"),
                rs.getString("preview_video_url"),
                rs.getString("status"),
                rs.getBoolean("is_featured"),
                findTagsByCourse(courseId),
                findCourseSections(courseId)
        ));

        return results.isEmpty() ? CourseDetailResponse.empty(courseId) : results.getFirst();
    }

    @Override
    public List<CourseSummaryResponse> findFeaturedCourses() {
        String sql = """
                SELECT c.course_id, c.title, c.slug, c.level, c.price, c.course_image_url,
                       u.full_name AS instructor_name, c.average_rating, c.total_reviews, c.is_featured
                FROM courses c
                JOIN users u ON u.id = c.instructor_id
                WHERE c.status = 'Published' AND c.deleted_at IS NULL AND c.is_featured = TRUE
                ORDER BY c.average_rating DESC, c.created_at DESC
                LIMIT 10
                """;
        return jdbcTemplate.query(sql, Map.of(), this::mapCourseSummary);
    }

    @Override
    public List<LookupResponse> findCategories() {
        String sql = "SELECT category_id, name, slug FROM categories ORDER BY name";
        return jdbcTemplate.query(sql, Map.of(), (rs, rowNum) -> new LookupResponse(
                uuid(rs, "category_id"),
                rs.getString("name"),
                rs.getString("slug")
        ));
    }

    @Override
    public List<LookupResponse> findTags() {
        String sql = "SELECT tag_id, name, slug FROM tags ORDER BY name";
        return jdbcTemplate.query(sql, Map.of(), (rs, rowNum) -> new LookupResponse(
                uuid(rs, "tag_id"),
                rs.getString("name"),
                rs.getString("slug")
        ));
    }

    @Override
    public List<CourseSectionResponse> findCourseSections(UUID courseId) {
        String sql = """
                SELECT section_id, course_id, title, sort_order
                FROM course_sections
                WHERE course_id = :courseId
                ORDER BY sort_order, created_at
                """;
        MapSqlParameterSource params = new MapSqlParameterSource("courseId", courseId.toString());
        return jdbcTemplate.query(sql, params, (rs, rowNum) -> {
            UUID sectionId = uuid(rs, "section_id");
            return new CourseSectionResponse(
                    sectionId,
                    uuid(rs, "course_id"),
                    rs.getString("title"),
                    rs.getInt("sort_order"),
                    findLessonsBySection(sectionId)
            );
        });
    }

    private List<LookupResponse> findTagsByCourse(UUID courseId) {
        String sql = """
                SELECT t.tag_id, t.name, t.slug
                FROM tags t
                JOIN course_tags ct ON ct.tag_id = t.tag_id
                WHERE ct.course_id = :courseId
                ORDER BY t.name
                """;
        return jdbcTemplate.query(
                sql,
                new MapSqlParameterSource("courseId", courseId.toString()),
                (rs, rowNum) -> new LookupResponse(uuid(rs, "tag_id"), rs.getString("name"), rs.getString("slug"))
        );
    }

    private List<LessonResponse> findLessonsBySection(UUID sectionId) {
        String sql = """
                SELECT lesson_id, section_id, title, video_url, thumbnail_url, duration, content, sort_order,
                       lesson_type, video_quality, is_preview, transcript_url
                FROM lessons
                WHERE section_id = :sectionId AND deleted_at IS NULL
                ORDER BY sort_order, created_at
                """;
        return jdbcTemplate.query(
                sql,
                new MapSqlParameterSource("sectionId", sectionId.toString()),
                (rs, rowNum) -> new LessonResponse(
                        uuid(rs, "lesson_id"),
                        uuid(rs, "section_id"),
                        rs.getString("title"),
                        rs.getString("video_url"),
                        rs.getString("thumbnail_url"),
                        Duration.ofSeconds(rs.getLong("duration")),
                        rs.getString("content"),
                        rs.getInt("sort_order"),
                        rs.getString("lesson_type"),
                        rs.getString("video_quality"),
                        rs.getBoolean("is_preview"),
                        rs.getString("transcript_url"),
                        rs.getBoolean("is_preview")
                )
        );
    }

    private String buildCourseWhere(CourseSearchRequest request, Map<String, Object> params, boolean includeStatusFilter) {
        StringBuilder where = new StringBuilder("WHERE c.status = 'Published' AND c.deleted_at IS NULL");
        if (request == null) {
            return where.toString();
        }
        if (request.keyword() != null && !request.keyword().isBlank()) {
            where.append(" AND (LOWER(c.title) LIKE :keyword OR LOWER(c.description) LIKE :keyword)");
            params.put("keyword", "%" + request.keyword().toLowerCase() + "%");
        }
        if (request.categoryId() != null) {
            where.append(" AND c.category_id = :categoryId");
            params.put("categoryId", request.categoryId().toString());
        }
        if (request.tagId() != null) {
            where.append(" AND EXISTS (SELECT 1 FROM course_tags ct WHERE ct.course_id = c.course_id AND ct.tag_id = :tagId)");
            params.put("tagId", request.tagId().toString());
        }
        if (request.level() != null && !request.level().isBlank()) {
            where.append(" AND LOWER(c.level) = :level");
            params.put("level", normalizeLevel(request.level()));
        }
        if (request.minPrice() != null) {
            where.append(" AND c.price >= :minPrice");
            params.put("minPrice", request.minPrice());
        }
        if (request.maxPrice() != null) {
            where.append(" AND c.price <= :maxPrice");
            params.put("maxPrice", request.maxPrice());
        }
        if (includeStatusFilter && request.status() != null && !request.status().isBlank()) {
            where.append(" AND LOWER(c.status) = :status");
            params.put("status", request.status().toLowerCase());
        }
        if (request.instructorId() != null) {
            where.append(" AND c.instructor_id = :instructorId");
            params.put("instructorId", request.instructorId().toString());
        }
        return where.toString();
    }

    private String buildOrderBy(String sort) {
        if (sort == null || sort.isBlank()) {
            return "ORDER BY c.is_featured DESC, c.average_rating DESC, c.created_at DESC";
        }
        return switch (sort.toLowerCase()) {
            case "price_asc" -> "ORDER BY c.price ASC, c.created_at DESC";
            case "price_desc" -> "ORDER BY c.price DESC, c.created_at DESC";
            case "rating" -> "ORDER BY c.average_rating DESC, c.total_reviews DESC";
            case "newest" -> "ORDER BY c.created_at DESC";
            case "popular" -> "ORDER BY c.total_reviews DESC, c.average_rating DESC";
            case "best_seller" -> "ORDER BY (SELECT COUNT(*) FROM enrollments e WHERE e.course_id = c.course_id) DESC, c.created_at DESC";
            default -> "ORDER BY c.is_featured DESC, c.average_rating DESC, c.created_at DESC";
        };
    }

    private String normalizeLevel(String level) {
        return switch (level.toLowerCase()) {
            case "beginner" -> "beginner";
            case "intermediate" -> "intermediate";
            case "advanced" -> "advanced";
            default -> level.toLowerCase();
        };
    }

    private CourseSummaryResponse mapCourseSummary(ResultSet rs, int rowNum) throws SQLException {
        return new CourseSummaryResponse(
                uuid(rs, "course_id"),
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

    private UUID uuid(ResultSet rs, String column) throws SQLException {
        String value = rs.getString(column);
        return value == null ? null : UUID.fromString(value);
    }
}
