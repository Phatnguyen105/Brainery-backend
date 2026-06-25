package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.BadRequestException;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.OrderRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.CheckoutRequest;
import com.fudn.brainery.presentation.response.OrderResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
public class OrderRepositoryAdapter implements OrderRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public OrderRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public OrderResponse checkout(String userEmail, CheckoutRequest request) {
        String userId = findUserId(userEmail);
        String cartId = findCartId(userId);
        List<CartCourse> items = findCartItems(cartId);
        if (items.isEmpty()) {
            throw new BadRequestException(messageResolver, "bad_request.cart_empty");
        }

        Coupon coupon = findCoupon(request == null ? null : request.couponCode());
        BigDecimal totalAmount = items.stream()
                .map(CartCourse::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discountAmount = coupon == null
                ? BigDecimal.ZERO
                : coupon.discountFor(totalAmount);
        BigDecimal finalPrice = totalAmount.subtract(discountAmount).max(BigDecimal.ZERO);
        String orderId = UUID.randomUUID().toString();

        jdbcTemplate.update(
                """
                INSERT INTO orders (order_id, user_id, coupon_id, total_amount, payment_method, status, order_source)
                VALUES (:orderId, :userId, :couponId, :totalAmount, :paymentMethod, 'Pending', :orderSource)
                """,
                new MapSqlParameterSource()
                        .addValue("orderId", orderId)
                        .addValue("userId", userId)
                        .addValue("couponId", coupon == null ? null : coupon.id())
                        .addValue("totalAmount", totalAmount)
                        .addValue("paymentMethod", paymentMethod(request))
                        .addValue("orderSource", orderSource(request))
        );

        insertOrderDetails(orderId, items, discountAmount);
        if (coupon != null) {
            jdbcTemplate.update(
                    "UPDATE coupons SET used_count = used_count + 1 WHERE coupon_id = :couponId",
                    Map.of("couponId", coupon.id())
            );
        }
        jdbcTemplate.update("DELETE FROM cart_items WHERE cart_id = :cartId", Map.of("cartId", cartId));

        return new OrderResponse(
                UUID.fromString(orderId),
                userEmail,
                "Pending",
                totalAmount,
                discountAmount,
                finalPrice,
                LocalDateTime.now()
        );
    }

    @Override
    public Page<OrderResponse> findMyOrders(String userEmail, Pageable pageable) {
        String userId = findUserId(userEmail);
        return findOrders("WHERE o.user_id = :userId", Map.of("userId", userId), pageable);
    }

    @Override
    public Page<OrderResponse> findAdminOrders(Pageable pageable) {
        return findOrders("", Map.of(), pageable);
    }

    private Page<OrderResponse> findOrders(String where, Map<String, ?> filters, Pageable pageable) {
        String sql = """
                SELECT o.order_id, u.email, o.status, o.total_amount,
                       COALESCE(SUM(od.discount_applied), 0) AS discount_amount,
                       COALESCE(SUM(od.final_price), o.total_amount) AS final_price,
                       o.created_at
                FROM orders o
                JOIN users u ON u.id = o.user_id
                LEFT JOIN order_details od ON od.order_id = o.order_id
                %s
                GROUP BY o.order_id, u.email, o.status, o.total_amount, o.created_at
                ORDER BY o.created_at DESC
                LIMIT :limit OFFSET :offset
                """.formatted(where);
        MapSqlParameterSource params = new MapSqlParameterSource();
        filters.forEach(params::addValue);
        params
                .addValue("limit", pageable.getPageSize())
                .addValue("offset", pageable.getOffset());
        List<OrderResponse> orders = jdbcTemplate.query(sql, params, this::mapOrder);
        String countSql = """
                SELECT COUNT(*)
                FROM orders o
                JOIN users u ON u.id = o.user_id
                %s
                """.formatted(where);
        Long total = jdbcTemplate.queryForObject(
                countSql,
                new MapSqlParameterSource(filters),
                Long.class
        );
        return new PageImpl<>(orders, pageable, total == null ? 0 : total);
    }

    @Override
    public OrderResponse findOrder(String userEmail, UUID orderId) {
        String userId = findUserId(userEmail);
        return findOrder(orderId, "AND o.user_id = :userId", Map.of("userId", userId));
    }

    @Override
    public OrderResponse findAdminOrder(UUID orderId) {
        return findOrder(orderId, "", Map.of());
    }

    private OrderResponse findOrder(UUID orderId, String filter, Map<String, ?> filters) {
        String sql = """
                SELECT o.order_id, u.email, o.status, o.total_amount,
                       COALESCE(SUM(od.discount_applied), 0) AS discount_amount,
                       COALESCE(SUM(od.final_price), o.total_amount) AS final_price,
                       o.created_at
                FROM orders o
                JOIN users u ON u.id = o.user_id
                LEFT JOIN order_details od ON od.order_id = o.order_id
                WHERE o.order_id = :orderId %s
                GROUP BY o.order_id, u.email, o.status, o.total_amount, o.created_at
                """.formatted(filter);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("orderId", orderId.toString());
        filters.forEach(params::addValue);
        List<OrderResponse> orders = jdbcTemplate.query(sql, params, this::mapOrder);
        if (orders.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.order");
        }
        return orders.getFirst();
    }

    @Override
    public OrderResponse markOrderPaid(UUID orderId) {
        int updated = jdbcTemplate.update(
                "UPDATE orders SET status = 'Paid', paid_at = CURRENT_TIMESTAMP WHERE order_id = :orderId",
                Map.of("orderId", orderId.toString())
        );
        if (updated == 0) {
            throw new NotFoundException(messageResolver, "not_found.order");
        }
        activateEnrollments(orderId.toString());

        String sql = """
                SELECT o.order_id, u.email, o.status, o.total_amount,
                       COALESCE(SUM(od.discount_applied), 0) AS discount_amount,
                       COALESCE(SUM(od.final_price), o.total_amount) AS final_price,
                       o.created_at
                FROM orders o
                JOIN users u ON u.id = o.user_id
                LEFT JOIN order_details od ON od.order_id = o.order_id
                WHERE o.order_id = :orderId
                GROUP BY o.order_id, u.email, o.status, o.total_amount, o.created_at
                """;
        return jdbcTemplate.query(sql, Map.of("orderId", orderId.toString()), this::mapOrder).getFirst();
    }

    private void activateEnrollments(String orderId) {
        List<Map<String, Object>> courses = jdbcTemplate.queryForList(
                """
                SELECT o.user_id, od.course_id
                FROM orders o
                JOIN order_details od ON od.order_id = o.order_id
                WHERE o.order_id = :orderId
                """,
                Map.of("orderId", orderId)
        );
        for (Map<String, Object> row : courses) {
            jdbcTemplate.update(
                    """
                    INSERT IGNORE INTO enrollments
                        (enrollment_id, user_id, course_id, progress, learning_status)
                    VALUES
                        (:enrollmentId, :userId, :courseId, 0.00, 'NotStarted')
                    """,
                    new MapSqlParameterSource()
                            .addValue("enrollmentId", UUID.randomUUID().toString())
                            .addValue("userId", row.get("user_id"))
                            .addValue("courseId", row.get("course_id"))
            );
        }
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

    private String findCartId(String userId) {
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT cart_id FROM carts WHERE user_id = :userId AND deleted_at IS NULL",
                Map.of("userId", userId),
                String.class
        );
        if (ids.isEmpty()) {
            throw new BadRequestException(messageResolver, "bad_request.cart_empty");
        }
        return ids.getFirst();
    }

    private List<CartCourse> findCartItems(String cartId) {
        String sql = """
                SELECT c.course_id, c.price
                FROM cart_items ci
                JOIN courses c ON c.course_id = ci.course_id
                WHERE ci.cart_id = :cartId AND c.status = 'Published' AND c.deleted_at IS NULL
                ORDER BY ci.created_at
                """;
        return jdbcTemplate.query(
                sql,
                Map.of("cartId", cartId),
                (rs, rowNum) -> new CartCourse(rs.getString("course_id"), rs.getBigDecimal("price"))
        );
    }

    private Coupon findCoupon(String code) {
        if (!StringUtils.hasText(code)) {
            return null;
        }
        String sql = """
                SELECT coupon_id, discount_percent, discount_amount
                FROM coupons
                WHERE UPPER(code) = UPPER(:code)
                  AND is_active = 'Active'
                  AND deleted_at IS NULL
                  AND (expired_at IS NULL OR expired_at > CURRENT_TIMESTAMP)
                  AND (max_usage IS NULL OR used_count < max_usage)
                """;
        List<Coupon> coupons = jdbcTemplate.query(
                sql,
                Map.of("code", code.trim()),
                (rs, rowNum) -> new Coupon(
                        rs.getString("coupon_id"),
                        rs.getBigDecimal("discount_percent"),
                        rs.getBigDecimal("discount_amount")
                )
        );
        if (coupons.isEmpty()) {
            throw new BadRequestException(messageResolver, "bad_request.coupon_invalid");
        }
        return coupons.getFirst();
    }

    private void insertOrderDetails(String orderId, List<CartCourse> items, BigDecimal discountAmount) {
        BigDecimal remainingDiscount = discountAmount;
        BigDecimal totalAmount = total(items);
        List<MapSqlParameterSource> batch = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            CartCourse item = items.get(i);
            BigDecimal itemDiscount = BigDecimal.ZERO;
            if (discountAmount.compareTo(BigDecimal.ZERO) > 0 && totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                itemDiscount = i == items.size() - 1
                        ? remainingDiscount
                        : discountAmount.multiply(item.price())
                                .divide(totalAmount, 2, RoundingMode.HALF_UP)
                                .min(item.price());
            }
            remainingDiscount = remainingDiscount.subtract(itemDiscount).max(BigDecimal.ZERO);
            BigDecimal finalPrice = item.price().subtract(itemDiscount).max(BigDecimal.ZERO);
            batch.add(new MapSqlParameterSource()
                    .addValue("detailId", UUID.randomUUID().toString())
                    .addValue("orderId", orderId)
                    .addValue("courseId", item.courseId())
                    .addValue("price", item.price())
                    .addValue("discount", itemDiscount)
                    .addValue("finalPrice", finalPrice));
        }
        jdbcTemplate.batchUpdate(
                """
                INSERT INTO order_details
                    (order_detail_id, order_id, course_id, price_at_purchase, discount_applied, final_price)
                VALUES (:detailId, :orderId, :courseId, :price, :discount, :finalPrice)
                """,
                batch.toArray(MapSqlParameterSource[]::new)
        );
    }

    private BigDecimal total(List<CartCourse> items) {
        return items.stream().map(CartCourse::price).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String paymentMethod(CheckoutRequest request) {
        if (request != null && StringUtils.hasText(request.paymentMethod())) {
            return request.paymentMethod();
        }
        return "MANUAL";
    }

    private String orderSource(CheckoutRequest request) {
        if (request != null && StringUtils.hasText(request.orderSource())) {
            return switch (request.orderSource()) {
                case "Android", "iOS", "Web" -> request.orderSource();
                default -> "Android";
            };
        }
        return "Android";
    }

    private OrderResponse mapOrder(ResultSet rs, int rowNum) throws SQLException {
        return new OrderResponse(
                UUID.fromString(rs.getString("order_id")),
                rs.getString("email"),
                rs.getString("status"),
                rs.getBigDecimal("total_amount"),
                rs.getBigDecimal("discount_amount"),
                rs.getBigDecimal("final_price"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }

    private record CartCourse(String courseId, BigDecimal price) {
        private CartCourse(String courseId, BigDecimal price) {
            this.courseId = courseId;
            this.price = price == null ? BigDecimal.ZERO : price;
        }
    }

    private record Coupon(String id, BigDecimal discountPercent, BigDecimal discountAmount) {
        private BigDecimal discountFor(BigDecimal totalAmount) {
            BigDecimal percentDiscount = discountPercent == null
                    ? BigDecimal.ZERO
                    : totalAmount.multiply(discountPercent)
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal fixedDiscount = discountAmount == null ? BigDecimal.ZERO : discountAmount;
            return percentDiscount.add(fixedDiscount).min(totalAmount).max(BigDecimal.ZERO);
        }
    }
}
