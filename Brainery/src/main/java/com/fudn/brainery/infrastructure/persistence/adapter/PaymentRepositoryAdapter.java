package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.PaymentRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.TransactionRequest;
import com.fudn.brainery.presentation.response.TransactionResponse;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
public class PaymentRepositoryAdapter implements PaymentRepository {

    private static final Pattern TRANSACTION_ID_PATTERN = Pattern.compile("\"transactionId\"\\s*:\\s*\"([^\"]+)\"");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public PaymentRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public TransactionResponse createTransaction(String userEmail, UUID orderId, TransactionRequest request) {
        OrderPaymentInfo order = findOrder(userEmail, orderId);
        String transactionId = UUID.randomUUID().toString();
        BigDecimal amount = order.finalPrice();
        String transactionCode = "PAYOS-" + transactionId.substring(0, 8).toUpperCase();
        jdbcTemplate.update(
                """
                INSERT INTO transactions
                    (transaction_id, order_id, payment_provider_id, provider, transaction_code,
                     amount, status, store_platform, store_receipt, purchase_token, confirmed_at)
                VALUES
                    (:transactionId, :orderId, :providerId, :provider, :transactionCode,
                     :amount, 'Pending', :storePlatform, :storeReceipt, :purchaseToken, NULL)
                """,
                new MapSqlParameterSource()
                        .addValue("transactionId", transactionId)
                        .addValue("orderId", orderId.toString())
                        .addValue("providerId", providerId(request))
                        .addValue("provider", provider(request))
                        .addValue("transactionCode", transactionCode)
                        .addValue("amount", amount)
                        .addValue("storePlatform", storePlatform(request))
                        .addValue("storeReceipt", request == null ? null : request.storeReceipt())
                        .addValue("purchaseToken", request == null ? null : request.purchaseToken())
        );
        return findTransaction(transactionId);
    }

    @Override
    public TransactionResponse handlePaymentWebhook(String provider, String payload) {
        String transactionId = transactionIdFromPayload(payload);
        if (!StringUtils.hasText(transactionId)) {
            return TransactionResponse.webhook(provider);
        }

        int updated = jdbcTemplate.update(
                """
                UPDATE transactions
                SET status = 'Success', confirmed_at = CURRENT_TIMESTAMP
                WHERE transaction_id = :transactionId AND provider = :provider
                """,
                new MapSqlParameterSource()
                        .addValue("transactionId", transactionId)
                        .addValue("provider", provider)
        );
        if (updated == 0) {
            throw new NotFoundException(messageResolver, "not_found.transaction");
        }

        TransactionResponse transaction = findTransaction(transactionId);
        jdbcTemplate.update(
                "UPDATE orders SET status = 'Paid', paid_at = CURRENT_TIMESTAMP WHERE order_id = :orderId",
                Map.of("orderId", transaction.orderId().toString())
        );
        activateEnrollments(transaction.orderId().toString());
        return transaction;
    }

    @Override
    public Page<TransactionResponse> findMyTransactions(String userEmail, Pageable pageable) {
        String userId = findUserId(userEmail);
        return findTransactions("WHERE o.user_id = :userId", Map.of("userId", userId), pageable);
    }

    @Override
    public Page<TransactionResponse> findAdminTransactions(Pageable pageable) {
        return findTransactions("", Map.of(), pageable);
    }

    private Page<TransactionResponse> findTransactions(String where, Map<String, ?> filters, Pageable pageable) {
        String sql = """
                SELECT t.transaction_id, t.order_id, t.provider, t.amount, t.status, t.created_at, t.transaction_code
                FROM transactions t
                JOIN orders o ON o.order_id = t.order_id
                %s
                ORDER BY t.created_at DESC
                LIMIT :limit OFFSET :offset
                """.formatted(where);
        MapSqlParameterSource params = new MapSqlParameterSource();
        filters.forEach(params::addValue);
        params.addValue("limit", pageable.getPageSize()).addValue("offset", pageable.getOffset());
        List<TransactionResponse> transactions = jdbcTemplate.query(sql, params, this::mapTransaction);
        String countSql = """
                SELECT COUNT(*)
                FROM transactions t
                JOIN orders o ON o.order_id = t.order_id
                %s
                """.formatted(where);
        Long total = jdbcTemplate.queryForObject(countSql, new MapSqlParameterSource(filters), Long.class);
        return new PageImpl<>(transactions, pageable, total == null ? 0 : total);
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

    private OrderPaymentInfo findOrder(String userEmail, UUID orderId) {
        String userId = findUserId(userEmail);
        String sql = """
                SELECT o.order_id, o.user_id,
                       COALESCE(SUM(od.final_price), o.total_amount) AS final_price
                FROM orders o
                LEFT JOIN order_details od ON od.order_id = o.order_id
                WHERE o.order_id = :orderId AND o.user_id = :userId
                GROUP BY o.order_id, o.user_id, o.total_amount
                """;
        List<OrderPaymentInfo> orders = jdbcTemplate.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("orderId", orderId.toString())
                        .addValue("userId", userId),
                (rs, rowNum) -> new OrderPaymentInfo(
                        rs.getString("order_id"),
                        rs.getString("user_id"),
                        rs.getBigDecimal("final_price") == null ? BigDecimal.ZERO : rs.getBigDecimal("final_price")
                )
        );
        if (orders.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.order");
        }
        return orders.getFirst();
    }

    private TransactionResponse findTransaction(String transactionId) {
        String sql = """
                SELECT transaction_id, order_id, provider, amount, status, created_at, transaction_code
                FROM transactions
                WHERE transaction_id = :transactionId
                """;
        return jdbcTemplate.query(sql, Map.of("transactionId", transactionId), this::mapTransaction).getFirst();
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

    private String provider(TransactionRequest request) {
        if (request != null && StringUtils.hasText(request.provider())) {
            return request.provider();
        }
        return "payos-sandbox";
    }

    private String providerId(TransactionRequest request) {
        String value = request == null ? null : request.paymentProviderId();
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            UUID.fromString(value);
            return value;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private String storePlatform(TransactionRequest request) {
        String value = request == null ? null : request.storePlatform();
        if (!StringUtils.hasText(value)) {
            return "Web";
        }
        return switch (value) {
            case "GooglePlay", "AppStore", "Web" -> value;
            default -> "Web";
        };
    }

    private String transactionIdFromPayload(String payload) {
        if (!StringUtils.hasText(payload)) {
            return null;
        }
        Matcher matcher = TRANSACTION_ID_PATTERN.matcher(payload);
        return matcher.find() ? matcher.group(1) : null;
    }

    private TransactionResponse mapTransaction(ResultSet rs, int rowNum) throws SQLException {
        String transactionCode = rs.getString("transaction_code");
        return new TransactionResponse(
                UUID.fromString(rs.getString("transaction_id")),
                UUID.fromString(rs.getString("order_id")),
                rs.getString("provider"),
                rs.getBigDecimal("amount"),
                rs.getString("status"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                transactionCode,
                transactionCode == null ? null : "https://sandbox.payos.vn/payment/" + transactionCode,
                transactionCode == null
                        ? null
                        : "PAYOS|ORDER|" + rs.getString("order_id") + "|AMOUNT|" + rs.getBigDecimal("amount") + "|CODE|" + transactionCode
        );
    }

    private record OrderPaymentInfo(String orderId, String userId, BigDecimal finalPrice) {
    }
}
