package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.QuizRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.QuizRequest;
import com.fudn.brainery.presentation.response.QuizResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class QuizRepositoryAdapter implements QuizRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public QuizRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public List<QuizResponse> findLessonQuizzes(String userEmail, UUID lessonId) {
        return jdbcTemplate.query(
                """
                SELECT quiz_id, lesson_id, title
                FROM quizzes
                WHERE lesson_id = :lessonId
                ORDER BY created_at
                """,
                Map.of("lessonId", lessonId.toString()),
                (rs, rowNum) -> new QuizResponse(
                        UUID.fromString(rs.getString("quiz_id")),
                        UUID.fromString(rs.getString("lesson_id")),
                        rs.getString("title"),
                        null,
                        null
                )
        );
    }

    @Override
    public QuizResponse createQuiz(String instructorEmail, UUID lessonId, QuizRequest request) {
        ensureOwnLesson(instructorEmail, lessonId);
        UUID quizId = UUID.randomUUID();
        jdbcTemplate.update(
                """
                INSERT INTO quizzes (quiz_id, lesson_id, title)
                VALUES (:quizId, :lessonId, :title)
                """,
                new MapSqlParameterSource()
                        .addValue("quizId", quizId.toString())
                        .addValue("lessonId", lessonId.toString())
                        .addValue("title", request.title())
        );
        saveQuestions(quizId, request);
        return QuizResponse.fromRequest(quizId, lessonId, request);
    }

    @Override
    public QuizResponse updateQuiz(String instructorEmail, UUID quizId, QuizRequest request) {
        UUID lessonId = findLessonIdForQuiz(quizId);
        ensureOwnLesson(instructorEmail, lessonId);
        jdbcTemplate.update(
                "UPDATE quizzes SET title = :title WHERE quiz_id = :quizId",
                Map.of(
                        "quizId", quizId.toString(),
                        "title", request.title()
                )
        );
        jdbcTemplate.update(
                """
                DELETE qa
                FROM quiz_answers qa
                JOIN quiz_questions qq ON qq.question_id = qa.question_id
                WHERE qq.quiz_id = :quizId
                """,
                Map.of("quizId", quizId.toString())
        );
        jdbcTemplate.update(
                "DELETE FROM quiz_questions WHERE quiz_id = :quizId",
                Map.of("quizId", quizId.toString())
        );
        saveQuestions(quizId, request);
        return QuizResponse.fromRequest(quizId, lessonId, request);
    }

    @Override
    public void deleteQuiz(String instructorEmail, UUID quizId) {
        UUID lessonId = findLessonIdForQuiz(quizId);
        ensureOwnLesson(instructorEmail, lessonId);
        jdbcTemplate.update(
                "DELETE FROM quizzes WHERE quiz_id = :quizId",
                Map.of("quizId", quizId.toString())
        );
    }

    private void saveQuestions(UUID quizId, QuizRequest request) {
        if (request.questions() == null) {
            return;
        }
        for (QuizRequest.QuestionRequest question : request.questions()) {
            UUID questionId = UUID.randomUUID();
            String correctAnswer = question.answers() == null
                    ? null
                    : question.answers().stream()
                    .filter(answer -> Boolean.TRUE.equals(answer.correct()))
                    .map(QuizRequest.AnswerRequest::answerText)
                    .findFirst()
                    .orElse(null);
            jdbcTemplate.update(
                    """
                    INSERT INTO quiz_questions (question_id, quiz_id, question_text, question_type, correct_answer)
                    VALUES (:questionId, :quizId, :questionText, :questionType, :correctAnswer)
                    """,
                    new MapSqlParameterSource()
                            .addValue("questionId", questionId.toString())
                            .addValue("quizId", quizId.toString())
                            .addValue("questionText", question.questionText())
                            .addValue("questionType", normalizeQuestionType(question.questionType()))
                            .addValue("correctAnswer", correctAnswer)
            );
            if (question.answers() == null) {
                continue;
            }
            for (QuizRequest.AnswerRequest answer : question.answers()) {
                jdbcTemplate.update(
                        """
                        INSERT INTO quiz_answers (quiz_answer_id, question_id, option_text, is_correct)
                        VALUES (:answerId, :questionId, :optionText, :isCorrect)
                        """,
                        new MapSqlParameterSource()
                                .addValue("answerId", UUID.randomUUID().toString())
                                .addValue("questionId", questionId.toString())
                                .addValue("optionText", answer.answerText())
                                .addValue("isCorrect", Boolean.TRUE.equals(answer.correct()))
                );
            }
        }
    }

    private UUID findLessonIdForQuiz(UUID quizId) {
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT lesson_id FROM quizzes WHERE quiz_id = :quizId",
                Map.of("quizId", quizId.toString()),
                String.class
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
        return UUID.fromString(ids.getFirst());
    }

    private void ensureOwnLesson(String instructorEmail, UUID lessonId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM lessons l
                JOIN course_sections cs ON cs.section_id = l.section_id
                JOIN courses c ON c.course_id = cs.course_id
                JOIN users u ON u.id = c.instructor_id
                WHERE l.lesson_id = :lessonId
                  AND u.email = :email
                  AND l.deleted_at IS NULL
                """,
                Map.of(
                        "lessonId", lessonId.toString(),
                        "email", instructorEmail
                ),
                Integer.class
        );
        if (count == null || count == 0) {
            throw new NotFoundException(messageResolver, "not_found.course");
        }
    }

    private String normalizeQuestionType(String questionType) {
        if (questionType == null || questionType.isBlank()) {
            return "MultipleChoice";
        }
        return switch (questionType.toUpperCase()) {
            case "TRUEFALSE" -> "TrueFalse";
            case "SHORTANSWER" -> "ShortAnswer";
            default -> "MultipleChoice";
        };
    }
}
