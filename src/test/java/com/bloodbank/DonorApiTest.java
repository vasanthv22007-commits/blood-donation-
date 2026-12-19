package com.bloodbank;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL", "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class DonorApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    private static final String DONOR = "{\"name\":\"Ravi\",\"bloodGroup\":\"O+\",\"phone\":\"9876543210\",\"city\":\"Warangal\",\"age\":24}";

    @Test void registerThenSearchMasksPhone() throws Exception {
        mvc.perform(post("/api/donors").contentType(MediaType.APPLICATION_JSON).content(DONOR)).andExpect(status().isOk());
        mvc.perform(get("/api/donors/search").param("bloodGroup", "O+").param("city", "warangal"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].phone").value("XXXXXX3210"));
    }

    @Test void invalidBloodGroupRejected() throws Exception {
        mvc.perform(post("/api/donors").contentType(MediaType.APPLICATION_JSON)
            .content(DONOR.replace("O+", "Z+").replace("9876543210", "9876543211"))).andExpect(status().isBadRequest());
    }

    @Test void adminEndpointsNeedToken() throws Exception {
        mvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());
    }

    @Test void adminLoginGivesWorkingToken() throws Exception {
        String res = mvc.perform(post("/api/admin/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"admin\",\"password\":\"admin123\"}")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        String token = om.readTree(res).get("token").asText();
        mvc.perform(get("/api/admin/stats").header("Authorization", "Bearer " + token)).andExpect(status().isOk());
    }
}
