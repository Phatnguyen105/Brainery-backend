package com.fudn.brainery.integration;

import com.fudn.brainery.BraineryApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@SpringBootTest(classes = BraineryApplication.class)
class DbInspectTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void inspectDb() {
        List<Map<String, Object>> courses = jdbcTemplate.queryForList("SELECT * FROM courses");
        System.out.println("--- INSPECTION START ---");
        System.out.println("COURSES IN DB:");
        for (Map<String, Object> course : courses) {
            System.out.println("COURSE ID: [" + course.get("course_id") + "], TITLE: [" + course.get("title") + "], STATUS: [" + course.get("status") + "]");
        }

        List<Map<String, Object>> quizLessons = jdbcTemplate.queryForList("SELECT * FROM lessons");
        System.out.println("ALL LESSONS IN DB:");
        for (Map<String, Object> lesson : quizLessons) {
            System.out.println("LESSON ID: [" + lesson.get("lesson_id") + "], SECTION ID: [" + lesson.get("section_id") + "], TITLE: [" + lesson.get("title") + "], TYPE: [" + lesson.get("lesson_type") + "]");
        }

        List<Map<String, Object>> quizzes = jdbcTemplate.queryForList("SELECT * FROM quizzes");
        System.out.println("QUIZZES IN DB:");
        for (Map<String, Object> q : quizzes) {
            System.out.println("QUIZ ID: [" + q.get("quiz_id") + "], LESSON ID: [" + q.get("lesson_id") + "], TITLE: [" + q.get("title") + "]");
        }

        List<Map<String, Object>> quizQuestions = jdbcTemplate.queryForList("SELECT * FROM quiz_questions");
        System.out.println("QUIZ QUESTIONS IN DB:");
        for (Map<String, Object> qq : quizQuestions) {
            System.out.println("QUESTION ID: [" + qq.get("question_id") + "], QUIZ ID: [" + qq.get("quiz_id") + "], TEXT: [" + qq.get("question_text") + "], CORRECT ANSWER: [" + qq.get("correct_answer") + "]");
        }

        List<Map<String, Object>> enrollments = jdbcTemplate.queryForList("SELECT * FROM enrollments");
        System.out.println("ENROLLMENTS IN DB:");
        for (Map<String, Object> e : enrollments) {
            System.out.println("ENROLLMENT ID: [" + e.get("enrollment_id") + "], USER ID: [" + e.get("user_id") + "], COURSE ID: [" + e.get("course_id") + "], PROGRESS: [" + e.get("progress") + "]");
        }

        System.out.println("--- INSPECTION END ---");
    }

    @Autowired
    private com.fudn.brainery.domain.repository.QuizRepository quizRepository;

    @Test
    void testSubmitQuiz() {
        System.out.println("--- TEST SUBMIT QUIZ START ---");
        List<Map<String, Object>> users = jdbcTemplate.queryForList("SELECT * FROM users");
        System.out.println("USERS IN DB:");
        String studentEmail = null;
        for (Map<String, Object> u : users) {
            String email = (String) u.get("email");
            System.out.println("USER ID: [" + u.get("id") + "], EMAIL: [" + email + "]");
            if (email != null && email.contains("student")) {
                studentEmail = email;
            }
        }
        if (studentEmail == null && !users.isEmpty()) {
            studentEmail = (String) users.getFirst().get("email");
        }

        System.out.println("USING STUDENT EMAIL FOR TEST: " + studentEmail);

        List<Map<String, Object>> lessons = jdbcTemplate.queryForList("SELECT * FROM lessons");
        if (lessons.isEmpty()) {
            System.out.println("No lessons in DB to test!");
            return;
        }
        String lessonIdStr = (String) lessons.getFirst().get("lesson_id");
        UUID lessonId = UUID.fromString(lessonIdStr);
        System.out.println("USING LESSON ID FOR TEST: " + lessonId);

        // Make sure user is enrolled in the course of this lesson
        String courseIdStr = (String) jdbcTemplate.queryForObject(
                "SELECT cs.course_id FROM lessons l JOIN course_sections cs ON cs.section_id = l.section_id WHERE l.lesson_id = ?",
                new Object[]{lessonIdStr},
                String.class
        );
        String userIdStr = (String) jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?",
                new Object[]{studentEmail},
                String.class
        );
        // Delete if enrollment exists to start fresh, or insert if not exists
        jdbcTemplate.update("DELETE FROM enrollments WHERE user_id = ? AND course_id = ?", userIdStr, courseIdStr);
        String enrollmentId = UUID.randomUUID().toString();
        jdbcTemplate.update("INSERT INTO enrollments (enrollment_id, user_id, course_id, progress, is_completed, learning_status, enrolled_at) VALUES (?, ?, ?, 0.0, 0, 'Learning', NOW())",
                enrollmentId, userIdStr, courseIdStr);

        var quizzes = quizRepository.findLessonQuizzes(studentEmail, lessonId);
        System.out.println("QUIZZES FOR LESSON: " + quizzes);
        UUID mockQuizId = quizzes.getFirst().id();

        var submittedAnswers = List.of(
            new com.fudn.brainery.presentation.request.QuizSubmissionRequest.SubmittedAnswer(
                UUID.fromString("00000000-0000-0000-0000-000000000010"),
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                "Vừa học lý thuyết vừa làm thực hành"
            ),
            new com.fudn.brainery.presentation.request.QuizSubmissionRequest.SubmittedAnswer(
                UUID.fromString("00000000-0000-0000-0000-000000000011"),
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                "Đọc thông báo lỗi và debug từng bước"
            ),
            new com.fudn.brainery.presentation.request.QuizSubmissionRequest.SubmittedAnswer(
                UUID.fromString("00000000-0000-0000-0000-000000000012"),
                UUID.fromString("00000000-0000-0000-0000-000000000002"),
                "Hệ thống quản lý học tập trực tuyến (LMS)"
            )
        );

        com.fudn.brainery.presentation.request.QuizSubmissionRequest req = 
                new com.fudn.brainery.presentation.request.QuizSubmissionRequest(submittedAnswers);

        try {
            var res = quizRepository.submitQuiz(studentEmail, mockQuizId, req);
            System.out.println("SUBMISSION RESULT: score=" + res.score() + ", passed=" + res.passed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("--- TEST SUBMIT QUIZ END ---");
    }
}
