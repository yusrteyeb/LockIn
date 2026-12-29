package com.lockin.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-end walk through the whole API, the same way the Android app uses it. */
@SpringBootTest
class ApiFlowTest {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void authRules() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer nope"))
                .andExpect(status().isUnauthorized());

        String email = uniqueEmail();
        String token = register(email);
        call(get("/api/auth/me"), token).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));

        json(post("/api/auth/register"), null,
                "{\"fullName\":\"Again\",\"email\":\"" + email + "\",\"password\":\"secret1\"}")
                .andExpect(status().isBadRequest());
        json(post("/api/auth/login"), null, "{\"email\":\"" + email + "\",\"password\":\"wrong!!\"}")
                .andExpect(status().isUnauthorized());
        json(post("/api/auth/register"), null, "{\"fullName\":\"X\",\"email\":\"bad\",\"password\":\"123\"}")
                .andExpect(status().isBadRequest());

        call(post("/api/auth/logout"), token).andExpect(status().isNoContent());
        call(get("/api/auth/me"), token).andExpect(status().isUnauthorized());
    }

    @Test
    void fullStudentFlow() throws Exception {
        String token = register(uniqueEmail());

        // Subject
        long subjectId = id(json(post("/api/subjects"), token, "{\"name\":\"Java\",\"colorHex\":\"#4F7CF7\"}")
                .andExpect(status().isCreated()));
        json(post("/api/subjects"), token, "{\"name\":\"Bad\",\"colorHex\":\"blue\"}")
                .andExpect(status().isBadRequest());

        // Task
        long taskId = id(json(post("/api/tasks"), token, """
                {"title":"TP Android","subjectId":%d,"priority":"HIGH",
                 "dueDate":"%s","estimatedPomodoros":2}""".formatted(subjectId, LocalDate.now().plusDays(2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.subjectName").value("Java")));
        json(post("/api/tasks"), token, "{\"title\":\"\",\"priority\":\"LOW\",\"estimatedPomodoros\":1}")
                .andExpect(status().isBadRequest());

        // Planning
        String today = LocalDate.now().toString();
        json(post("/api/events"), token, """
                {"title":"Exam","type":"EXAM","date":"%s","startTime":"10:00","endTime":"09:00",
                 "reminderMinutes":30}""".formatted(today))
                .andExpect(status().isBadRequest());
        json(post("/api/events"), token, """
                {"title":"Cours Android","type":"COURSE","subjectId":%d,"date":"%s",
                 "startTime":"08:30","endTime":"10:00","location":"Amphi A","reminderMinutes":15}"""
                .formatted(subjectId, today))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.startTime").value("08:30"));
        call(get("/api/events?from=" + today + "&to=" + today), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Focus session counts on the task
        LocalDateTime end = LocalDateTime.now().withNano(0);
        json(post("/api/sessions"), token, """
                {"taskId":%d,"type":"FOCUS","plannedMinutes":25,"actualSeconds":1500,"completed":true,
                 "distractions":2,"startedAt":"%s","endedAt":"%s"}"""
                .formatted(taskId, DATE_TIME.format(end.minusMinutes(25)), DATE_TIME.format(end)))
                .andExpect(status().isCreated());
        call(get("/api/tasks/" + taskId), token)
                .andExpect(jsonPath("$.completedPomodoros").value(1))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Complete the task
        json(patch("/api/tasks/" + taskId + "/status"), token, "{\"status\":\"DONE\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedAt", notNullValue()));

        // Statistics
        call(get("/api/stats?range=WEEK"), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days").value(7))
                .andExpect(jsonPath("$.focusRounds").value(1))
                .andExpect(jsonPath("$.focusMinutes").value(25))
                .andExpect(jsonPath("$.tasksCompleted").value(1))
                .andExpect(jsonPath("$.distractions").value(2))
                .andExpect(jsonPath("$.breakdown", hasSize(7)));
        call(get("/api/stats?range=DAY&subjectId=" + subjectId), token)
                .andExpect(jsonPath("$.breakdown", hasSize(6)));
        call(get("/api/stats/overview"), token)
                .andExpect(jsonPath("$.subjectsProgress[0].name").value("Java"))
                .andExpect(jsonPath("$.subjectsProgress[0].percent").value(100))
                .andExpect(jsonPath("$.todayFocusRounds").value(1));

        // Another user cannot see this task
        String otherToken = register(uniqueEmail());
        call(get("/api/tasks/" + taskId), otherToken).andExpect(status().isNotFound());

        // Deleting the subject keeps the task
        call(delete("/api/subjects/" + subjectId), token).andExpect(status().isNoContent());
        call(get("/api/tasks/" + taskId), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subjectId", nullValue()));

        // Deleting the task keeps the statistics
        call(delete("/api/tasks/" + taskId), token).andExpect(status().isNoContent());
        call(get("/api/stats?range=WEEK"), token).andExpect(jsonPath("$.focusRounds").value(1));
    }

    // ---- helpers ----

    private String register(String email) throws Exception {
        String body = json(post("/api/auth/register"), null,
                "{\"fullName\":\"Test Student\",\"email\":\"" + email + "\",\"password\":\"secret1\"}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private ResultActions call(MockHttpServletRequestBuilder request, String token) throws Exception {
        if (token != null) {
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return mvc.perform(request);
    }

    private ResultActions json(MockHttpServletRequestBuilder request, String token, String body)
            throws Exception {
        return call(request.contentType(MediaType.APPLICATION_JSON).content(body), token);
    }

    private long id(ResultActions result) throws Exception {
        Number id = JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private static String uniqueEmail() {
        return UUID.randomUUID().toString().substring(0, 8) + "@test.tn";
    }
}
