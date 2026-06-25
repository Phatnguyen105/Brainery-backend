package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.CourseSectionRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.SectionRequest;
import com.fudn.brainery.presentation.response.CourseSectionResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CourseSectionRepositoryAdapter implements CourseSectionRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public CourseSectionRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public CourseSectionResponse createSection(String instructorEmail, UUID courseId, SectionRequest request) {
        ensureOwnCourse(instructorEmail, courseId);
        UUID sectionId = UUID.randomUUID();
        jdbcTemplate.update(
                """
                INSERT INTO course_sections (section_id, course_id, title, sort_order)
                VALUES (:sectionId, :courseId, :title, :sortOrder)
                """,
                new MapSqlParameterSource()
                        .addValue("sectionId", sectionId.toString())
                        .addValue("courseId", courseId.toString())
                        .addValue("title", request.title())
                        .addValue("sortOrder", request.sortOrder() == null ? 0 : request.sortOrder())
        );
        return findSection(sectionId);
    }

    @Override
    public CourseSectionResponse updateSection(String instructorEmail, UUID sectionId, SectionRequest request) {
        UUID courseId = findCourseIdForSection(sectionId);
        ensureOwnCourse(instructorEmail, courseId);
        jdbcTemplate.update(
                """
                UPDATE course_sections
                SET title = :title,
                    sort_order = :sortOrder
                WHERE section_id = :sectionId
                """,
                new MapSqlParameterSource()
                        .addValue("sectionId", sectionId.toString())
                        .addValue("title", request.title())
                        .addValue("sortOrder", request.sortOrder() == null ? 0 : request.sortOrder())
        );
        return findSection(sectionId);
    }

    @Override
    public void deleteSection(String instructorEmail, UUID sectionId) {
        UUID courseId = findCourseIdForSection(sectionId);
        ensureOwnCourse(instructorEmail, courseId);
        jdbcTemplate.update(
                "DELETE FROM course_sections WHERE section_id = :sectionId",
                Map.of("sectionId", sectionId.toString())
        );
    }

    private CourseSectionResponse findSection(UUID sectionId) {
        List<CourseSectionResponse> sections = jdbcTemplate.query(
                """
                SELECT section_id, course_id, title, sort_order
                FROM course_sections
                WHERE section_id = :sectionId
                """,
                Map.of("sectionId", sectionId.toString()),
                (rs, rowNum) -> new CourseSectionResponse(
                        UUID.fromString(rs.getString("section_id")),
                        UUID.fromString(rs.getString("course_id")),
                        rs.getString("title"),
                        rs.getInt("sort_order"),
                        List.of()
                )
        );
        if (sections.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
        return sections.getFirst();
    }

    private UUID findCourseIdForSection(UUID sectionId) {
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT course_id FROM course_sections WHERE section_id = :sectionId",
                Map.of("sectionId", sectionId.toString()),
                String.class
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
        return UUID.fromString(ids.getFirst());
    }

    private void ensureOwnCourse(String instructorEmail, UUID courseId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM courses c
                JOIN users u ON u.id = c.instructor_id
                WHERE c.course_id = :courseId
                  AND u.email = :email
                """,
                Map.of(
                        "courseId", courseId.toString(),
                        "email", instructorEmail
                ),
                Integer.class
        );
        if (count == null || count == 0) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
    }
}
