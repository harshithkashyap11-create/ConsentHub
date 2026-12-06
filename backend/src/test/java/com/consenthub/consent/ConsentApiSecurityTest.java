package com.consenthub.consent;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ConsentApiSecurityTest {
    @Autowired MockMvc http;

    @Test void consumerIsNotAllowedToListStudentGrants() throws Exception {
        http.perform(get("/api/v1/consents").with(jwt().jwt(t -> t
            .claim("azp", "talentportal").claim("realm_access", Map.of("roles", List.of("consumer"))))))
            .andExpect(status().isForbidden());
    }

    @Test void studentCannotCallProviderAuthorization() throws Exception {
        http.perform(post("/api/v1/access/authorize").contentType("application/json").content("{}")
            .with(jwt().jwt(t -> t.claim("azp", "consenthub-web").claim("realm_access", Map.of("roles", List.of("student"))))))
            .andExpect(status().isForbidden());
    }
}
