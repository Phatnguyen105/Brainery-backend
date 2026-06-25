package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.LessonRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.LessonRequest;
import com.fudn.brainery.presentation.response.LessonResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LessonRepositoryAdapter implements LessonRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public LessonRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public LessonResponse createLesson(String instructorEmail, UUID sectionId, LessonRequest request) {
        ensureOwnSection(instructorEmail, sectionId);
        UUID lessonId = UUID.randomUUID();
        jdbcTemplate.update(
                """
                INSERT INTO lessons (lesson_id, section_id, title, video_url, thumbnail_url, duration,
                                     content, sort_order, lesson_type, video_quality, is_preview, transcript_url)
                VALUES (:lessonId, :sectionId, :title, :videoUrl, :thumbnailUrl, :duration,
                        :content, :sortOrder, :lessonType, :videoQuality, :isPreview, :transcriptUrl)
                """,
                params(lessonId, sectionId, request)
        );
        return findLesson(lessonId, true);
    }

    @Override
    public LessonResponse updateLesson(String instructorEmail, UUID lessonId, LessonRequest request) {
        UUID sectionId = findSectionIdForLesson(lessonId);
        ensureOwnSection(instructorEmail, sectionId);
        jdbcTemplate.update(
                """
                UPDATE lessons
                SET title = :title,
                    video_url = :videoUrl,
                    thumbnail_url = :thumbnailUrl,
                    duration = :duration,
                    content = :content,
                    sort_order = :sortOrder,
                    lesson_type = :lessonType,
                    video_quality = :videoQuality,
                    is_preview = :isPreview,
                    transcript_url = :transcriptUrl
                WHERE lesson_id = :lessonId
                """,
                params(lessonId, sectionId, request)
        );
        return findLesson(lessonId, true);
    }

    @Override
    public void deleteLesson(String instructorEmail, UUID lessonId) {
        UUID sectionId = findSectionIdForLesson(lessonId);
        ensureOwnSection(instructorEmail, sectionId);
        jdbcTemplate.update(
                "UPDATE lessons SET deleted_at = CURRENT_TIMESTAMP WHERE lesson_id = :lessonId",
                Map.of("lessonId", lessonId.toString())
        );
    }

    private MapSqlParameterSource params(UUID lessonId, UUID sectionId, LessonRequest request) {
        return new MapSqlParameterSource()
                .addValue("lessonId", lessonId.toString())
                .addValue("sectionId", sectionId.toString())
                .addValue("title", request.title())
                .addValue("videoUrl", request.videoUrl())
                .addValue("thumbnailUrl", request.thumbnailUrl())
                .addValue("duration", request.duration() == null ? 0 : request.duration().toSeconds())
                .addValue("content", request.content())
                .addValue("sortOrder", request.sortOrder() == null ? 0 : request.sortOrder())
                .addValue("lessonType", normalizeLessonType(request.lessonType()))
                .addValue("videoQuality", request.videoQuality())
                .addValue("isPreview", Boolean.TRUE.equals(request.isPreview()))
                .addValue("transcriptUrl", request.transcriptUrl());
    }

    private LessonResponse findLesson(UUID lessonId, boolean fullAccess) {
        List<LessonResponse> lessons = jdbcTemplate.query(
                """
                SELECT lesson_id, section_id, title, video_url, thumbnail_url, duration, content, sort_order,
                       lesson_type, video_quality, is_preview, transcript_url
                FROM lessons
                WHERE lesson_id = :lessonId AND deleted_at IS NULL
                """,
                Map.of("lessonId", lessonId.toString()),
                (rs, rowNum) -> new LessonResponse(
                        UUID.fromString(rs.getString("lesson_id")),
                        UUID.fromString(rs.getString("section_id")),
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
                        fullAccess
                )
        );
        if (lessons.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
        return lessons.getFirst();
    }

    private UUID findSectionIdForLesson(UUID lessonId) {
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT section_id FROM lessons WHERE lesson_id = :lessonId AND deleted_at IS NULL",
                Map.of("lessonId", lessonId.toString()),
                String.class
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
        return UUID.fromString(ids.getFirst());
    }

    private void ensureOwnSection(String instructorEmail, UUID sectionId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM course_sections cs
                JOIN courses c ON c.course_id = cs.course_id
                JOIN users u ON u.id = c.instructor_id
                WHERE cs.section_id = :sectionId
                  AND u.email = :email
                """,
                Map.of(
                        "sectionId", sectionId.toString(),
                        "email", instructorEmail
                ),
                Integer.class
        );
        if (count == null || count == 0) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
    }

    private String normalizeLessonType(String lessonType) {
        if (lessonType == null || lessonType.isBlank()) {
            return "Video";
        }
        return switch (lessonType.toUpperCase()) {
            case "TEXT" -> "Text";
            case "QUIZ" -> "Quiz";
            default -> "Video";
        };
    }
}
