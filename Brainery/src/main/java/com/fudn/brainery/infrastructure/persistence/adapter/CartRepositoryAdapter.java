package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.DuplicateResourceException;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.CartRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.response.CartResponse;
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
public class CartRepositoryAdapter implements CartRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public CartRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public CartResponse findCart(String userEmail) {
        String userId = findUserId(userEmail);
        String cartId = ensureCart(userId);
        List<CourseSummaryResponse> items = findCartItems(cartId);
        BigDecimal total = items.stream()
                .map(CourseSummaryResponse::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(UUID.fromString(cartId), items, total);
    }

    @Override
    public CartResponse addCartItem(String userEmail, UUID courseId) {
        String userId = findUserId(userEmail);
        ensurePublishedCourse(courseId);
        ensureNotEnrolled(userId, courseId);
        String cartId = ensureCart(userId);
        jdbcTemplate.update(
                """
                INSERT IGNORE INTO cart_items (cart_item_id, cart_id, course_id)
                VALUES (:cartItemId, :cartId, :courseId)
                """,
                new MapSqlParameterSource()
                        .addValue("cartItemId", UUID.randomUUID().toString())
                        .addValue("cartId", cartId)
                        .addValue("courseId", courseId.toString())
        );
        return findCart(userEmail);
    }

    @Override
    public CartResponse removeCartItem(String userEmail, UUID courseId) {
        String userId = findUserId(userEmail);
        String cartId = ensureCart(userId);
        jdbcTemplate.update(
                "DELETE FROM cart_items WHERE cart_id = :cartId AND course_id = :courseId",
                new MapSqlParameterSource()
                        .addValue("cartId", cartId)
                        .addValue("courseId", courseId.toString())
        );
        return findCart(userEmail);
    }

    @Override
    public void clearCart(String userEmail) {
        String userId = findUserId(userEmail);
        String cartId = ensureCart(userId);
        jdbcTemplate.update("DELETE FROM cart_items WHERE cart_id = :cartId", Map.of("cartId", cartId));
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

    private String ensureCart(String userId) {
        List<String> existing = jdbcTemplate.queryForList(
                "SELECT cart_id FROM carts WHERE user_id = :userId AND deleted_at IS NULL",
                Map.of("userId", userId),
                String.class
        );
        if (!existing.isEmpty()) {
            return existing.getFirst();
        }

        String cartId = UUID.randomUUID().toString();
        jdbcTemplate.update(
                "INSERT INTO carts (cart_id, user_id) VALUES (:cartId, :userId)",
                new MapSqlParameterSource().addValue("cartId", cartId).addValue("userId", userId)
        );
        return cartId;
    }

    private List<CourseSummaryResponse> findCartItems(String cartId) {
        String sql = """
                SELECT c.course_id, c.title, c.slug, c.level, c.price, c.course_image_url,
                       u.full_name AS instructor_name, c.average_rating, c.total_reviews, c.is_featured
                FROM cart_items ci
                JOIN courses c ON c.course_id = ci.course_id
                JOIN users u ON u.id = c.instructor_id
                WHERE ci.cart_id = :cartId AND c.status = 'Published' AND c.deleted_at IS NULL
                  AND NOT EXISTS (
                      SELECT 1 FROM enrollments e
                      JOIN carts cart ON cart.cart_id = ci.cart_id
                      WHERE e.user_id = cart.user_id AND e.course_id = ci.course_id
                  )
                ORDER BY ci.created_at DESC
                """;
        return jdbcTemplate.query(sql, Map.of("cartId", cartId), this::mapCourseSummary);
    }

    private void ensureNotEnrolled(String userId, UUID courseId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM enrollments
                WHERE user_id = :userId AND course_id = :courseId
                """,
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("courseId", courseId.toString()),
                Integer.class
        );
        if (count != null && count > 0) {
            throw new DuplicateResourceException(messageResolver, "duplicate.enrollment");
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
