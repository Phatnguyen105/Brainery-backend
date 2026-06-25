package com.fudn.brainery.integration;

import com.fudn.brainery.BraineryApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Map;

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
            System.out.println("TITLE: [" + course.get("title") + "], STATUS: [" + course.get("status") + "], INSTRUCTOR: [" + course.get("instructor_id") + "], DELETED: [" + course.get("deleted_at") + "]");
        }
        System.out.println("--- INSPECTION END ---");
    }
}
