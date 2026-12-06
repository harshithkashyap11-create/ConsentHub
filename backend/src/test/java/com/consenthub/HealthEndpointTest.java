package com.consenthub;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HealthEndpointTest {
    @Autowired MockMvc http;
    @Test void healthEndpointIsPublic() throws Exception {
        http.perform(get("/actuator/health")).andExpect(status().isOk());
    }
    @Test void otherEndpointsRequireAuthentication() throws Exception {
        http.perform(get("/api/v1/consents")).andExpect(status().isUnauthorized());
    }
}
