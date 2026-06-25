package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.repository.LearningRepository;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.LearningProgressRequest;
import com.fudn.brainery.presentation.response.*;
import com.fudn.brainery.presentation.response.CourseProgressResponse.LessonProgressDto;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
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
    private final MessageResolver messageResolver;

    public LearningRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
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
                SELECT e.enrollment_id, e.course_id, e.learning_status, e.progress, e.enrolled_at, e.completed_at
                FROM enrollments e
                JOIN users u ON u.id = e.user_id
                WHERE u.email = :email AND e.course_id = :courseId
                """;
        List<EnrollmentStatusResponse> results = jdbcTemplate.query(
                sql,
                Map.of("email", userEmail, "courseId", courseId.toString()),
                (rs, rowNum) -> {
                    String enrollmentId = rs.getString("enrollment_id");
                    String status = normalizeStatus(rs.getString("learning_status"));
                    BigDecimal progress = rs.getBigDecimal("progress");
                    if (progress == null) progress = BigDecimal.ZERO;
                    java.sql.Timestamp enrolledAtTs = rs.getTimestamp("enrolled_at");
                    java.sql.Timestamp completedAtTs = rs.getTimestamp("completed_at");
                    LocalDateTime enrolledAt = enrolledAtTs != null ? enrolledAtTs.toLocalDateTime() : null;
                    LocalDateTime completedAt = completedAtTs != null ? completedAtTs.toLocalDateTime() : null;

                    // Query last watched lesson
                    List<Map<String, Object>> lastWatched = jdbcTemplate.queryForList(
                            """
                            SELECT lp.lesson_id, l.title
                            FROM lesson_progress lp
                            JOIN lessons l ON l.lesson_id = lp.lesson_id
                            WHERE lp.enrollment_id = :enrollmentId
                            ORDER BY lp.last_watched_at DESC
                            LIMIT 1
                            """,
                            Map.of("enrollmentId", enrollmentId)
                    );

                    UUID lastLessonId = null;
                    String lastLessonTitle = null;

                    if (!lastWatched.isEmpty()) {
                        lastLessonId = UUID.fromString((String) lastWatched.getFirst().get("lesson_id"));
                        lastLessonTitle = (String) lastWatched.getFirst().get("title");
                    } else {
                        // Fallback: first lesson of the course
                        List<Map<String, Object>> firstLesson = jdbcTemplate.queryForList(
                                """
                                SELECT l.lesson_id, l.title
                                FROM lessons l
                                JOIN course_sections cs ON cs.section_id = l.section_id
                                WHERE cs.course_id = :courseId AND l.deleted_at IS NULL
                                ORDER BY cs.sort_order, l.sort_order
                                LIMIT 1
                                """,
                                Map.of("courseId", courseId.toString())
                        );
                        if (!firstLesson.isEmpty()) {
                            lastLessonId = UUID.fromString((String) firstLesson.getFirst().get("lesson_id"));
                            lastLessonTitle = (String) firstLesson.getFirst().get("title");
                        }
                    }

                    return new EnrollmentStatusResponse(
                            courseId,
                            status,
                            progress,
                            enrolledAt,
                            completedAt,
                            lastLessonId,
                            lastLessonTitle
                    );
                }
        );
        return results.isEmpty() ? EnrollmentStatusResponse.empty(courseId) : results.getFirst();
    }

    private UUID getUserId(String email) {
        List<String> ids = jdbcTemplate.query(
                "SELECT id FROM users WHERE email = :email AND deleted_at IS NULL",
                Map.of("email", email),
                (rs, rowNum) -> rs.getString("id")
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
        return UUID.fromString(ids.getFirst());
    }

    private UUID getCourseIdFromLesson(UUID lessonId) {
        List<String> ids = jdbcTemplate.query(
                """
                SELECT cs.course_id
                FROM lessons l
                JOIN course_sections cs ON cs.section_id = l.section_id
                WHERE l.lesson_id = :lessonId AND l.deleted_at IS NULL
                """,
                Map.of("lessonId", lessonId.toString()),
                (rs, rowNum) -> rs.getString("course_id")
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.course");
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
            throw new NotFoundException(messageResolver, "not_found.course");
        }
        return UUID.fromString(ids.getFirst());
    }

    @Override
    public LearningProgressResponse updateLessonProgress(String userEmail, UUID lessonId, LearningProgressRequest request) {
        UUID userId = getUserId(userEmail);
        UUID courseId = getCourseIdFromLesson(lessonId);
        UUID enrollmentId = getEnrollmentId(userId, courseId);

        // Check if progress already exists
        List<String> progressIds = jdbcTemplate.query(
                "SELECT progress_id FROM lesson_progress WHERE enrollment_id = :enrollmentId AND lesson_id = :lessonId",
                Map.of("enrollmentId", enrollmentId.toString(), "lessonId", lessonId.toString()),
                (rs, rowNum) -> rs.getString("progress_id")
        );

        boolean isCompleted = request.isCompleted() != null && request.isCompleted();

        if (progressIds.isEmpty()) {
            jdbcTemplate.update(
                    """
                    INSERT INTO lesson_progress (progress_id, enrollment_id, lesson_id, user_id, watched_seconds, last_position_seconds, completed_percent, is_completed, last_watched_at)
                    VALUES (:progressId, :enrollmentId, :lessonId, :userId, :watchedSeconds, :lastPositionSeconds, :completedPercent, :isCompleted, NOW())
                    """,
                    Map.of(
                            "progressId", UUID.randomUUID().toString(),
                            "enrollmentId", enrollmentId.toString(),
                            "lessonId", lessonId.toString(),
                            "userId", userId.toString(),
                            "watchedSeconds", request.watchedSeconds() != null ? request.watchedSeconds() : 0,
                            "lastPositionSeconds", request.lastPositionSeconds() != null ? request.lastPositionSeconds() : 0,
                            "completedPercent", request.completedPercent() != null ? request.completedPercent() : BigDecimal.ZERO,
                            "isCompleted", isCompleted
                    )
            );
        } else {
            jdbcTemplate.update(
                    """
                    UPDATE lesson_progress
                    SET watched_seconds = :watchedSeconds, last_position_seconds = :lastPositionSeconds,
                        completed_percent = :completedPercent, is_completed = :isCompleted, last_watched_at = NOW()
                    WHERE progress_id = :progressId
                    """,
                    Map.of(
                            "progressId", progressIds.getFirst(),
                            "watchedSeconds", request.watchedSeconds() != null ? request.watchedSeconds() : 0,
                            "lastPositionSeconds", request.lastPositionSeconds() != null ? request.lastPositionSeconds() : 0,
                            "completedPercent", request.completedPercent() != null ? request.completedPercent() : BigDecimal.ZERO,
                            "isCompleted", isCompleted
                    )
            );
        }

        if (isCompleted) {
            // Save to lesson_completions
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM lesson_completions WHERE enrollment_id = :enrollmentId AND lesson_id = :lessonId",
                    Map.of("enrollmentId", enrollmentId.toString(), "lessonId", lessonId.toString()),
                    Integer.class
            );
            if (count == null || count == 0) {
                jdbcTemplate.update(
                        "INSERT INTO lesson_completions (completion_id, enrollment_id, lesson_id, completed_at) VALUES (:id, :enrollmentId, :lessonId, NOW())",
                        Map.of(
                                "id", UUID.randomUUID().toString(),
                                "enrollmentId", enrollmentId.toString(),
                                "lessonId", lessonId.toString()
                        )
                );
            }
        }

        // Recalculate overall course progress
        updateCourseOverallProgress(enrollmentId, courseId);

        return new LearningProgressResponse(
                lessonId,
                request.watchedSeconds(),
                request.lastPositionSeconds(),
                request.completedPercent(),
                isCompleted,
                LocalDateTime.now()
        );
    }

    private void updateCourseOverallProgress(UUID enrollmentId, UUID courseId) {
        Integer totalLessons = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM lessons l
                JOIN course_sections cs ON cs.section_id = l.section_id
                WHERE cs.course_id = :courseId AND l.deleted_at IS NULL
                """,
                Map.of("courseId", courseId.toString()),
                Integer.class
        );

        Integer completedLessons = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT lesson_id) FROM lesson_completions WHERE enrollment_id = :enrollmentId",
                Map.of("enrollmentId", enrollmentId.toString()),
                Integer.class
        );

        double progress = 0.0;
        if (totalLessons != null && totalLessons > 0) {
            progress = (completedLessons != null ? completedLessons : 0) * 100.0 / totalLessons;
            if (progress > 100.0) progress = 100.0;
        }

        boolean isCompleted = progress >= 100.0;
        String status = isCompleted ? "Completed" : "Learning";

        jdbcTemplate.update(
                """
                UPDATE enrollments
                SET progress = :progress, is_completed = :isCompleted, learning_status = :status,
                    last_accessed_at = NOW(), completed_at = :completedAt
                WHERE enrollment_id = :enrollmentId
                """,
                Map.of(
                        "enrollmentId", enrollmentId.toString(),
                        "progress", BigDecimal.valueOf(progress),
                        "isCompleted", isCompleted,
                        "status", status,
                        "completedAt", isCompleted ? java.sql.Timestamp.valueOf(LocalDateTime.now()) : null
                )
        );
    }

    @Override
    public LearningProgressResponse completeLesson(String userEmail, UUID lessonId) {
        return updateLessonProgress(userEmail, lessonId, new LearningProgressRequest(0, 0, BigDecimal.valueOf(100), true));
    }

    @Override
    public CourseProgressResponse findCourseProgress(String userEmail, UUID courseId) {
        UUID userId = getUserId(userEmail);
        UUID enrollmentId = getEnrollmentId(userId, courseId);

        BigDecimal overallProgress = jdbcTemplate.queryForObject(
                "SELECT progress FROM enrollments WHERE enrollment_id = :enrollmentId",
                Map.of("enrollmentId", enrollmentId.toString()),
                BigDecimal.class
        );
        if (overallProgress == null) overallProgress = BigDecimal.ZERO;

        List<String> completedIdsStr = jdbcTemplate.query(
                "SELECT lesson_id FROM lesson_completions WHERE enrollment_id = :enrollmentId",
                Map.of("enrollmentId", enrollmentId.toString()),
                (rs, rowNum) -> rs.getString("lesson_id")
        );
        List<UUID> completedLessonIds = completedIdsStr.stream().map(UUID::fromString).toList();

        List<LessonProgressDto> lessonProgresses = jdbcTemplate.query(
                "SELECT lesson_id, watched_seconds, last_position_seconds, completed_percent, is_completed FROM lesson_progress WHERE enrollment_id = :enrollmentId",
                Map.of("enrollmentId", enrollmentId.toString()),
                (rs, rowNum) -> new LessonProgressDto(
                        UUID.fromString(rs.getString("lesson_id")),
                        rs.getInt("watched_seconds"),
                        rs.getInt("last_position_seconds"),
                        rs.getBigDecimal("completed_percent"),
                        rs.getBoolean("is_completed")
                )
        );

        return new CourseProgressResponse(courseId, overallProgress, completedLessonIds, lessonProgresses);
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
