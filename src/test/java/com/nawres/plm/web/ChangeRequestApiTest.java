package com.nawres.plm.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChangeRequestApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void movesThroughTheHappyPathAndRecordsHistory() throws Exception {
        long id = createComplete();

        transition(id, "IN_REVIEW").andExpect(status().isOk()).andExpect(jsonPath("$.state").value("IN_REVIEW"));
        transition(id, "APPROVED").andExpect(status().isOk()).andExpect(jsonPath("$.state").value("APPROVED"));
        transition(id, "RELEASED").andExpect(status().isOk()).andExpect(jsonPath("$.state").value("RELEASED"));

        // Newest entry first: the release we just did.
        mvc.perform(get("/api/change-requests/{id}/audit", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].action").value("TRANSITIONED"))
                .andExpect(jsonPath("$[0].toState").value("RELEASED"));
    }

    @Test
    void rejectsATransitionThatIsNotOnTheMap() throws Exception {
        long id = createComplete();
        // DRAFT cannot jump straight to APPROVED.
        transition(id, "APPROVED").andExpect(status().isConflict());
    }

    @Test
    void refusesReviewWhenTheRequestIsIncomplete() throws Exception {
        String body = """
                {"title":"vague idea","requester":"alice","priority":"LOW"}
                """;
        long id = extractId(mvc.perform(post("/api/change-requests")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()));

        transition(id, "IN_REVIEW").andExpect(status().isUnprocessableEntity());
    }

    private long createComplete() throws Exception {
        String body = """
                {"title":"tighten bracket","description":"holes off by 2mm","requester":"alice",
                 "assignee":"bob","affectedItem":"bracket-A","priority":"HIGH"}
                """;
        return extractId(mvc.perform(post("/api/change-requests")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.state").value("DRAFT"))
                .andExpect(jsonPath("$.number").value(matchesPattern("ECR-\\d{6}"))));
    }

    private ResultActions transition(long id, String target) throws Exception {
        return mvc.perform(post("/api/change-requests/{id}/transitions", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"targetState\":\"" + target + "\"}"));
    }

    private long extractId(ResultActions actions) throws Exception {
        String json = actions.andReturn().getResponse().getContentAsString();
        return mapper.readTree(json).get("id").asLong();
    }
}
