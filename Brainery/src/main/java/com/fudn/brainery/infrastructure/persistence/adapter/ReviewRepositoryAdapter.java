package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.BadRequestException;
import com.fudn.brainery.domain.exception.DuplicateResourceException;
import com.fudn.brainery.domain.exception.ForbiddenException;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.ReviewRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.ReviewRequest;
import com.fudn.brainery.presentation.response.ReviewResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReviewRepositoryAdapter implements ReviewRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public ReviewRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public Page<ReviewResponse> findCourseReviews(UUID courseId, Pageable pageable) {
        String sql = """
                SELECT r.review_id, r.course_id, u.email AS user_email, r.rating, r.comment AS content, r.created_at
                FROM reviews r
                JOIN enrollments e ON e.enrollment_id = r.enrollment_id
                JOIN users u ON u.id = e.user_id
                WHERE r.course_id = :courseId AND r.deleted_at IS NULL
                ORDER BY r.created_at DESC
                LIMIT :limit OFFSET :offset
                """;

        Map<String, Object> params = Map.of(
                "courseId", courseId.toString(),
                "limit", pageable.getPageSize(),
                "offset", pageable.getOffset()
        );

        List<ReviewResponse> reviews = jdbcTemplate.query(sql, params, (rs, rowNum) -> new ReviewResponse(
                UUID.fromString(rs.getString("review_id")),
                UUID.fromString(rs.getString("course_id")),
                rs.getString("user_email"),
                rs.getInt("rating"),
                rs.getString("content"),
                rs.getTimestamp("created_at").toLocalDateTime()
        ));

        String countSql = "SELECT COUNT(*) FROM reviews WHERE course_id = :courseId AND deleted_at IS NULL";
        Long total = jdbcTemplate.queryForObject(countSql, Map.of("courseId", courseId.toString()), Long.class);

        return new PageImpl<>(reviews, pageable, total == null ? 0 : total);
    }

    @Override
    public ReviewResponse createReview(String userEmail, UUID courseId, ReviewRequest request) {
        UUID userId = getUserId(userEmail);
        UUID enrollmentId = getEnrollmentId(userId, courseId);

        // Check if review already exists
        String checkSql = "SELECT COUNT(*) FROM reviews WHERE enrollment_id = :enrollmentId AND deleted_at IS NULL";
        Long count = jdbcTemplate.queryForObject(checkSql, Map.of("enrollmentId", enrollmentId.toString()), Long.class);
        if (count != null && count > 0) {
            throw new DuplicateResourceException(messageResolver, "duplicate.review");
        }

        UUID reviewId = UUID.randomUUID();
        String insertSql = """
                INSERT INTO reviews (review_id, course_id, enrollment_id, rating, comment, created_at, modified_at)
                VALUES (:reviewId, :courseId, :enrollmentId, :rating, :comment, NOW(), NOW())
                """;

        jdbcTemplate.update(insertSql, Map.of(
                "reviewId", reviewId.toString(),
                "courseId", courseId.toString(),
                "enrollmentId", enrollmentId.toString(),
                "rating", request.rating(),
                "comment", request.content() == null ? "" : request.content()
        ));

        updateCourseStats(courseId);

        return new ReviewResponse(reviewId, courseId, userEmail, request.rating(), request.content(), LocalDateTime.now());
    }

    @Override
    public ReviewResponse updateReview(String userEmail, UUID reviewId, ReviewRequest request) {
        // Verify ownership and get courseId
        String querySql = """
                SELECT r.course_id, r.enrollment_id
                FROM reviews r
                JOIN enrollments e ON e.enrollment_id = r.enrollment_id
                JOIN users u ON u.id = e.user_id
                WHERE r.review_id = :reviewId AND u.email = :userEmail AND r.deleted_at IS NULL
                """;

        List<Map<String, Object>> results = jdbcTemplate.queryForList(querySql, Map.of(
                "reviewId", reviewId.toString(),
                "userEmail", userEmail
        ));

        if (results.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.resource");
        }

        UUID courseId = UUID.fromString((String) results.getFirst().get("course_id"));

        String updateSql = """
                UPDATE reviews
                SET rating = :rating, comment = :comment, modified_at = NOW()
                WHERE review_id = :reviewId
                """;

        jdbcTemplate.update(updateSql, Map.of(
                "rating", request.rating(),
                "comment", request.content() == null ? "" : request.content(),
                "reviewId", reviewId.toString()
        ));

        updateCourseStats(courseId);

        return new ReviewResponse(reviewId, courseId, userEmail, request.rating(), request.content(), LocalDateTime.now());
    }

    @Override
    public void deleteReview(String userEmail, UUID reviewId) {
        // Find review detail and course_id
        String querySql = """
                SELECT r.course_id, u.email AS author_email
                FROM reviews r
                JOIN enrollments e ON e.enrollment_id = r.enrollment_id
                JOIN users u ON u.id = e.user_id
                WHERE r.review_id = :reviewId AND r.deleted_at IS NULL
                """;

        List<Map<String, Object>> results = jdbcTemplate.queryForList(querySql, Map.of("reviewId", reviewId.toString()));
        if (results.isEmpty()) {
            return;
        }

        Map<String, Object> row = results.getFirst();
        UUID courseId = UUID.fromString((String) row.get("course_id"));
        String authorEmail = (String) row.get("author_email");

        boolean isAuthor = authorEmail.equalsIgnoreCase(userEmail);
        boolean isAdmin = checkIsAdmin(userEmail);

        if (!isAuthor && !isAdmin) {
            throw new ForbiddenException(messageResolver, "forbidden.access_denied");
        }

        String deleteSql = """
                UPDATE reviews
                SET deleted_at = NOW()
                WHERE review_id = :reviewId
                """;

        jdbcTemplate.update(deleteSql, Map.of("reviewId", reviewId.toString()));

        updateCourseStats(courseId);
    }

    private UUID getUserId(String email) {
        List<String> ids = jdbcTemplate.query(
                "SELECT id FROM users WHERE email = :email AND deleted_at IS NULL",
                Map.of("email", email),
                (rs, rowNum) -> rs.getString("id")
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.user");
        }
        return UUID.fromString(ids.getFirst());
    }

    private UUID getEnrollmentId(UUID userId, UUID courseId) {
        List<String> ids = jdbcTemplate.query(
                "SELECT enrollment_id FROM enrollments WHERE user_id = :userId AND course_id = :courseId",
                Map.of("userId", userId.toString(), "courseId", courseId.toString()),
                (rs, rowNum) -> rs.getString("enrollment_id")
        );
        if (ids.isEmpty()) {
            throw new ForbiddenException(messageResolver, "bad_request.enrollment_required_for_review");
        }
        return UUID.fromString(ids.getFirst());
    }

    private boolean checkIsAdmin(String email) {
        String sql = """
                SELECT COUNT(*)
                FROM user_roles ur
                JOIN roles r ON r.role_id = ur.role_id
                JOIN users u ON u.id = ur.user_id
                WHERE u.email = :email AND r.role_name = 'Admin'
                """;
        Long count = jdbcTemplate.queryForObject(sql, Map.of("email", email), Long.class);
        return count != null && count > 0;
    }

    private void updateCourseStats(UUID courseId) {
        String statsSql = """
                SELECT COUNT(*) as total_reviews, AVG(rating) as avg_rating
                FROM reviews
                WHERE course_id = :courseId AND deleted_at IS NULL
                """;
        jdbcTemplate.query(statsSql, Map.of("courseId", courseId.toString()), rs -> {
            if (rs.next()) {
                int totalReviews = rs.getInt("total_reviews");
                double avgRating = rs.getDouble("avg_rating");

                jdbcTemplate.update(
                        "UPDATE courses SET average_rating = :avgRating, total_reviews = :totalReviews WHERE course_id = :courseId",
                        Map.of(
                                "avgRating", avgRating,
                                "totalReviews", totalReviews,
                                "courseId", courseId.toString()
                        )
                );
            }
        });
    }
}
