package com.example.backendexample.task.interfaces.http;

import java.net.URI;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class TaskApiTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void createsAndReadsTaskThroughMybatis() throws Exception {
        var response = mvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":"  Review the design  "}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Review the design"))
            .andReturn().getResponse();

        String taskPath = URI.create(response.getHeader("Location")).getPath();
        String taskId = taskPath.substring("/tasks/".length());
        mvc.perform(get(taskPath))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(taskId))
            .andExpect(jsonPath("$.title").value("Review the design"));
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        mvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":" "}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsTitleLongerThanTheDomainLimit() throws Exception {
        mvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":"%s"}
                    """.formatted("字".repeat(121))))
            .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownTask() throws Exception {
        mvc.perform(get("/tasks/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }
}
