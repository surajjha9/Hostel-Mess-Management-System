package com.oned.hostelmess;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-end API tests against an in-memory H2 database with demo data. */
@SpringBootTest
@AutoConfigureMockMvc
class HostelMessApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    private final String today = LocalDate.now(ZoneId.of("Asia/Kolkata")).toString();

    private String login(String user, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + mapper.readTree(body).get("token").asText();
    }

    @Test
    void healthAndMetaArePublic() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/api/meta")).andExpect(status().isOk()).andExpect(jsonPath("$.today").value(today));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"suraj\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointsNeedLogin() throws Exception {
        mvc.perform(get("/api/student/day")).andExpect(status().isUnauthorized());
    }

    @Test
    void studentCanOrderThenSkipButNotDuplicate() throws Exception {
        String token = login("suraj", "1234");
        String order = "{\"date\":\"" + today + "\",\"mealType\":\"LUNCH\",\"response\":\"ORDER\"}";

        mvc.perform(post("/api/orders").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(order))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
        // same response again: still a single record
        mvc.perform(post("/api/orders").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(order))
                .andExpect(status().isOk());
        // change mind: skip
        mvc.perform(post("/api/orders").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(order.replace("ORDER", "SKIP")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SKIPPED"));

        mvc.perform(get("/api/student/day").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meals[1].mealType").value("LUNCH"))
                .andExpect(jsonPath("$.meals[1].response").value("SKIP"));
    }

    @Test
    void studentCannotOrderForPastDate() throws Exception {
        String token = login("suraj", "1234");
        String past = LocalDate.parse(today).minusDays(1).toString();
        mvc.perform(post("/api/orders").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + past + "\",\"mealType\":\"DINNER\",\"response\":\"ORDER\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void studentCannotUseKitchenOrAdminApi() throws Exception {
        String token = login("suraj", "1234");
        mvc.perform(get("/api/kitchen/summary").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/users").header("Authorization", token)).andExpect(status().isForbidden());
    }

    @Test
    void kitchenFlow() throws Exception {
        String student = login("suraj", "1234");
        String json = mvc.perform(post("/api/orders").header("Authorization", student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + today + "\",\"mealType\":\"DINNER\",\"response\":\"ORDER\"}"))
                .andReturn().getResponse().getContentAsString();
        long orderId = mapper.readTree(json).get("id").asLong();

        String kitchen = login("kitchen", "1234");
        mvc.perform(get("/api/kitchen/summary").header("Authorization", kitchen))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meals.length()").value(3));

        mvc.perform(patch("/api/kitchen/orders/" + orderId + "/status").header("Authorization", kitchen)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"COOKING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COOKING"));

        // once cooking has started the student cannot switch to skip
        mvc.perform(post("/api/orders").header("Authorization", student).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + today + "\",\"mealType\":\"DINNER\",\"response\":\"SKIP\"}"))
                .andExpect(status().isConflict());

        // menu update is visible to students
        mvc.perform(put("/api/menus").header("Authorization", kitchen).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + today + "\",\"mealType\":\"BREAKFAST\",\"items\":\"Poha, Tea\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/menus").header("Authorization", student))
                .andExpect(jsonPath("$.meals[0].items").value("Poha, Tea"));

        mvc.perform(get("/api/kitchen/orders/export").header("Authorization", kitchen))
                .andExpect(status().isOk());
    }

    @Test
    void registerNewStudentAndAdminReport() throws Exception {
        String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test Student\",\"username\":\"tester1\",\"password\":\"secret12\",\"roomNumber\":\"999\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode user = mapper.readTree(body).get("user");
        org.junit.jupiter.api.Assertions.assertEquals("STUDENT", user.get("role").asText());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Dup\",\"username\":\"tester1\",\"password\":\"secret12\",\"roomNumber\":\"1\"}"))
                .andExpect(status().isConflict());

        String admin = login("admin", "1234");
        mvc.perform(get("/api/admin/reports?days=7").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.daily.length()").value(7));
    }
}
