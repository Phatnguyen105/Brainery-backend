package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.WishlistRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class WishlistRepositoryAdapter implements WishlistRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public WishlistRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public List<CourseSummaryResponse> findWishlist(String userEmail) {
        String userId = findUserId(userEmail);
        String sql = """
                SELECT c.course_id, c.title, c.slug, c.level, c.price, c.course_image_url,
                       u.full_name AS instructor_name, c.average_rating, c.total_reviews, c.is_featured
                FROM wishlists w
                JOIN courses c ON c.course_id = w.course_id
                JOIN users u ON u.id = c.instructor_id
                WHERE w.user_id = :userId AND c.status = 'Published' AND c.deleted_at IS NULL
                ORDER BY w.created_at DESC
                """;
        return jdbcTemplate.query(sql, Map.of("userId", userId), this::mapCourseSummary);
    }

    @Override
    public void addWishlist(String userEmail, UUID courseId) {
        String userId = findUserId(userEmail);
        ensurePublishedCourse(courseId);
        jdbcTemplate.update(
                """
                INSERT IGNORE INTO wishlists (wishlist_id, user_id, course_id)
                VALUES (:wishlistId, :userId, :courseId)
                """,
                new MapSqlParameterSource()
                        .addValue("wishlistId", UUID.randomUUID().toString())
                        .addValue("userId", userId)
                        .addValue("courseId", courseId.toString())
        );
    }

    @Override
    public void removeWishlist(String userEmail, UUID courseId) {
        String userId = findUserId(userEmail);
        jdbcTemplate.update(
                "DELETE FROM wishlists WHERE user_id = :userId AND course_id = :courseId",
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("courseId", courseId.toString())
        );
    }

    private String findUserId(String userEmail) {
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT id FROM users WHERE email = :email AND deleted_at IS NULL",
                Map.of("email", userEmail),
                String.class
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.user");
        }
        return ids.getFirst();
    }

    private void ensurePublishedCourse(UUID courseId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM courses WHERE course_id = :courseId AND status = 'Published' AND deleted_at IS NULL",
                Map.of("courseId", courseId.toString()),
                Integer.class
        );
        if (count == null || count == 0) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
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
