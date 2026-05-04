package nl.fitnessapi.api.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WeightEntryControllerFunctionalTest {
    private static final String STRONG_PASSWORD = "Welkom123";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listRejectsRequestsWithoutBearerToken() throws Exception {
        mockMvc.perform(get("/api/weight-entries"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/weight-entries"));
    }

    @Test
    void createReturnsCreatedWeightEntry() throws Exception {
        String token = registerAndLogin("entry_user");

        mockMvc.perform(post("/api/weight-entries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weightEntryRequest("82.40", "2026-05-01T07:30:00", "Morning weigh-in")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", notNullValue()))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.weightKg").value(82.40))
                .andExpect(jsonPath("$.measuredAt").value("2026-05-01T07:30:00"))
                .andExpect(jsonPath("$.note").value("Morning weigh-in"));
    }

    @Test
    void listReturnsOnlyCurrentUserEntriesNewestFirst() throws Exception {
        String currentUserToken = registerAndLogin("current_user");
        String otherUserToken = registerAndLogin("other_user");
        createEntry(currentUserToken, "83.00", "2026-04-25T07:30:00", "Older");
        createEntry(otherUserToken, "70.00", "2026-04-26T07:30:00", "Hidden");
        createEntry(currentUserToken, "82.50", "2026-05-02T07:30:00", "Newest");

        mockMvc.perform(get("/api/weight-entries")
                        .header("Authorization", "Bearer " + currentUserToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].weightKg").value(82.50))
                .andExpect(jsonPath("$[0].note").value("Newest"))
                .andExpect(jsonPath("$[1].weightKg").value(83.00))
                .andExpect(jsonPath("$[1].note").value("Older"));
    }

    @Test
    void getUpdateAndDeleteOwnEntry() throws Exception {
        String token = registerAndLogin("crud_user");
        long entryId = createEntry(token, "82.40", "2026-05-01T07:30:00", "Initial");

        mockMvc.perform(get("/api/weight-entries/{id}", entryId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(entryId))
                .andExpect(jsonPath("$.weightKg").value(82.40));

        mockMvc.perform(put("/api/weight-entries/{id}", entryId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weightEntryRequest("81.90", "2026-05-02T07:30:00", "Updated")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(entryId))
                .andExpect(jsonPath("$.weightKg").value(81.90))
                .andExpect(jsonPath("$.note").value("Updated"));

        mockMvc.perform(delete("/api/weight-entries/{id}", entryId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/weight-entries/{id}", entryId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotReadUpdateOrDeleteAnotherUsersEntry() throws Exception {
        String ownerToken = registerAndLogin("owner_user");
        String otherToken = registerAndLogin("isolated_user");
        long ownerEntryId = createEntry(ownerToken, "82.40", "2026-05-01T07:30:00", "Private");

        mockMvc.perform(get("/api/weight-entries/{id}", ownerEntryId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/weight-entries/{id}", ownerEntryId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weightEntryRequest("77.70", "2026-05-02T07:30:00", "Nope")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/weight-entries/{id}", ownerEntryId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void createRejectsOutOfRangeWeight() throws Exception {
        String token = registerAndLogin("range_user");

        mockMvc.perform(post("/api/weight-entries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weightEntryRequest("10.00", "2026-05-01T07:30:00", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("weightKg must be at least 20.0."));
    }

    private long createEntry(String token, String weightKg, String measuredAt, String note) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/weight-entries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weightEntryRequest(weightKg, measuredAt, note)))
                .andExpect(status().isCreated())
                .andReturn();

        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private String registerAndLogin(String username) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, STRONG_PASSWORD)))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, STRONG_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(loginResult.getResponse().getContentAsString(), "$.accessToken");
    }

    private String weightEntryRequest(String weightKg, String measuredAt, String note) {
        return """
                {
                  "weightKg": %s,
                  "measuredAt": "%s",
                  "note": "%s"
                }
                """.formatted(weightKg, measuredAt, note);
    }
}


