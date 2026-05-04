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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WeightInsightControllerFunctionalTest {
    private static final String STRONG_PASSWORD = "Welkom123";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void emptyUserDataReturnsEmptyInsightShape() throws Exception {
        String token = registerAndLogin("empty_insights");

        mockMvc.perform(get("/api/weight-insights")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latestWeightKg").doesNotExist())
                .andExpect(jsonPath("$.latestMeasuredAt").doesNotExist())
                .andExpect(jsonPath("$.changeSincePreviousKg").doesNotExist())
                .andExpect(jsonPath("$.fourWeekChangeKg").doesNotExist())
                .andExpect(jsonPath("$.minWeightKg").doesNotExist())
                .andExpect(jsonPath("$.maxWeightKg").doesNotExist())
                .andExpect(jsonPath("$.weeklyAverages", hasSize(0)))
                .andExpect(jsonPath("$.trendSummary").value("No entries yet"));
    }

    @Test
    void insightsReturnLatestChangeWeeklyAveragesAndFourWeekTrend() throws Exception {
        String token = registerAndLogin("insight_user");
        createEntry(token, "84.00", "2026-04-01T07:30:00");
        createEntry(token, "83.00", "2026-04-20T07:30:00");
        createEntry(token, "82.00", "2026-04-22T07:30:00");
        createEntry(token, "81.50", "2026-05-01T07:30:00");

        mockMvc.perform(get("/api/weight-insights")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latestWeightKg").value(81.50))
                .andExpect(jsonPath("$.latestMeasuredAt").value("2026-05-01T07:30:00"))
                .andExpect(jsonPath("$.changeSincePreviousKg").value(-0.50))
                .andExpect(jsonPath("$.fourWeekChangeKg").value(-1.50))
                .andExpect(jsonPath("$.minWeightKg").value(81.50))
                .andExpect(jsonPath("$.maxWeightKg").value(84.00))
                .andExpect(jsonPath("$.weeklyAverages", hasSize(3)))
                .andExpect(jsonPath("$.weeklyAverages[0].averageWeightKg").value(81.50))
                .andExpect(jsonPath("$.weeklyAverages[0].entryCount").value(1))
                .andExpect(jsonPath("$.weeklyAverages[1].averageWeightKg").value(82.50))
                .andExpect(jsonPath("$.weeklyAverages[1].entryCount").value(2))
                .andExpect(jsonPath("$.trendSummary").value("Weight is trending down"));
    }

    @Test
    void insightsOnlyUseCurrentUsersEntries() throws Exception {
        String currentUserToken = registerAndLogin("current_insights");
        String otherUserToken = registerAndLogin("other_insights");
        createEntry(currentUserToken, "82.00", "2026-05-01T07:30:00");
        createEntry(otherUserToken, "70.00", "2026-05-02T07:30:00");

        mockMvc.perform(get("/api/weight-insights")
                        .header("Authorization", "Bearer " + currentUserToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latestWeightKg").value(82.00))
                .andExpect(jsonPath("$.minWeightKg").value(82.00))
                .andExpect(jsonPath("$.maxWeightKg").value(82.00));
    }

    private void createEntry(String token, String weightKg, String measuredAt) throws Exception {
        mockMvc.perform(post("/api/weight-entries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "weightKg": %s,
                                  "measuredAt": "%s",
                                  "note": ""
                                }
                                """.formatted(weightKg, measuredAt)))
                .andExpect(status().isCreated());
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
}


