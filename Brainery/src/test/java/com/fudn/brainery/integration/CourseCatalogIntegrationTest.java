package com.fudn.brainery.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

import com.fudn.brainery.BraineryApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(classes = BraineryApplication.class)
class CourseCatalogIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void categoriesEndpointRunsThroughControllerServiceRepositoryAndDatabase() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void adminCoursesEndpointRequiresAuthenticationThroughSecurityFilterChain() throws Exception {
        mockMvc.perform(get("/api/admin/courses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCoursesEndpointAllowsAdminRole() throws Exception {
        mockMvc.perform(get("/api/admin/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void adminCoursesEndpointRejectsWrongRole() throws Exception {
        mockMvc.perform(get("/api/admin/courses"))
                .andExpect(status().isForbidden());
    }

    @Test
    void enrollmentEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/enrollments")
                        .contentType("application/json")
                        .content("""
                                {
                                  "courseId": "00000000-0000-0000-0000-000000000000"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void lessonCreateEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/instructor/sections/{sectionId}/lessons", "00000000-0000-0000-0000-000000000000")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Intro"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void lessonCreateEndpointRejectsWrongRole() throws Exception {
        mockMvc.perform(post("/api/instructor/sections/{sectionId}/lessons", "00000000-0000-0000-0000-000000000000")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Intro"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void progressEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/me/lessons/{lessonId}/progress", "00000000-0000-0000-0000-000000000000")
                        .contentType("application/json")
                        .content("""
                                {
                                  "watchedSeconds": 1
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    @WithMockUser(roles = "GUEST")
    void progressEndpointRejectsGuestRole() throws Exception {
        mockMvc.perform(post("/api/me/lessons/{lessonId}/progress", "00000000-0000-0000-0000-000000000000")
                        .contentType("application/json")
                        .content("""
                                {
                                  "watchedSeconds": 1
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }
}
