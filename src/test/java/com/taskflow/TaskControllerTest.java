package com.taskflow;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerTest {

    @Autowired
    private MockMvc mvc;

    /** Crée une tâche et renvoie son identifiant (utilisé par les tests de mise à jour). */
    private String createTask(String title) throws Exception {
        MvcResult result = mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    @Test
    void createTask_returns201() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Rapport\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Rapport"))
                .andExpect(jsonPath("$.status").value("todo"));
    }

    @Test
    void createTask_blankTitle_returns400() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTask_missingTitle_returns400() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"sans titre\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTask_longTitle_returns201() throws Exception {
        String longTitle = "T".repeat(255);
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + longTitle + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value(longTitle));
    }

    @Test
    void listTasks_returns200() throws Exception {
        mvc.perform(get("/api/tasks")).andExpect(status().isOk());
    }

    @Test
    void updateTask_statusChanged_returns200() throws Exception {
        String id = createTask("Tâche à mettre à jour");
        mvc.perform(patch("/api/tasks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"in_progress\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("in_progress"));
    }

    @Test
    void updateTask_toDone_returns200() throws Exception {
        String id = createTask("Tâche à terminer");
        mvc.perform(patch("/api/tasks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"done\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("done"));
    }

    @Test
    void updateTask_invalidStatus_returns400() throws Exception {
        String id = createTask("Statut invalide");
        mvc.perform(patch("/api/tasks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"bogus\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUnknownTask_returns404() throws Exception {
        mvc.perform(patch("/api/tasks/inconnu").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"done\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void malformedJson_returns400() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{oops"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void liveness_isUp() throws Exception {
        mvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void slowRoute_respondsOk() throws Exception {
        mvc.perform(get("/api/demo/slow"))
                .andExpect(status().isOk())
                .andExpect(content().string("slow response"));
    }
}
