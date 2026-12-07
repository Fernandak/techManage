package com.techmanage.security;

import com.techmanage.entity.User;
import com.techmanage.entity.UserType;
import com.techmanage.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import java.util.UUID;
import static com.techmanage.security.TestCredentials.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiAuthorizationTest {
    private static final String DB="jdbc:h2:mem:techmanage_security_"+UUID.randomUUID();
    @DynamicPropertySource static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",()->DB);
        TestCredentials.configure(registry);
    }
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    private Long id;
    private static final String PAYLOAD="""
            {"fullName":"Synthetic User","email":"new@example.invalid","phone":"+55 11 99999-9999",
             "birthDate":"1990-01-01","userType":"ADMIN"}
            """;
    @BeforeEach void seed() {
        users.deleteAll();
        var user=new User();
        user.setFullName("Synthetic Fixture"); user.setEmail("fixture@example.invalid");
        user.setPhone("+55 11 99999-9999"); user.setBirthDate(LocalDate.of(1990,1,1));
        user.setUserType(UserType.ADMIN);
        id=users.save(user).getId();
    }
    private static String bearer(String token) { return "Bearer "+token; }

    @Test void anonymousCannotReadOrMutate() throws Exception {
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized()).andExpect(header().string("WWW-Authenticate","Bearer"));
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(PAYLOAD)).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/users/{id}",id)).andExpect(status().isUnauthorized());
        assertEquals(1,users.count());
    }
    @Test void invalidAndMalformedTokensAreRejected() throws Exception {
        for(String header : new String[]{"Bearer "+"44".repeat(32),"Bearer short","Basic Zm9vOmJhcg==","Bearer "+READER.toUpperCase().replace('1','A')}) {
            mvc.perform(get("/api/users").header("Authorization",header)).andExpect(status().isUnauthorized());
        }
    }
    @Test void duplicateAuthorizationHeadersAreRejected() throws Exception {
        mvc.perform(get("/api/users").header("Authorization",bearer(READER),bearer(ADMIN))).andExpect(status().isUnauthorized());
    }
    @Test void queryTokenDoesNotAuthenticate() throws Exception {
        mvc.perform(get("/api/users").param("access_token",ADMIN)).andExpect(status().isUnauthorized());
    }
    @Test void readerCanAccessAllReadRoutes() throws Exception {
        mvc.perform(get("/api/users").header("Authorization",bearer(READER))).andExpect(status().isOk());
        mvc.perform(get("/api/users/page").header("Authorization",bearer(READER))).andExpect(status().isOk());
        mvc.perform(get("/api/users/{id}",id).header("Authorization",bearer(READER))).andExpect(status().isOk());
    }
    @Test void readerCannotCreateUpdateOrDeleteEvenWithAdminDomainPayload() throws Exception {
        mvc.perform(post("/api/users").header("Authorization",bearer(READER)).contentType(MediaType.APPLICATION_JSON).content(PAYLOAD)).andExpect(status().isForbidden());
        mvc.perform(put("/api/users/{id}",id).header("Authorization",bearer(READER)).contentType(MediaType.APPLICATION_JSON).content(PAYLOAD)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/users/{id}",id).header("Authorization",bearer(READER))).andExpect(status().isForbidden());
        assertEquals(1,users.count());
        assertEquals("fixture@example.invalid",users.findById(id).orElseThrow().getEmail());
    }
    @Test void editorCanCreateAndUpdateButCannotDelete() throws Exception {
        mvc.perform(post("/api/users").header("Authorization",bearer(EDITOR)).contentType(MediaType.APPLICATION_JSON).content(PAYLOAD)).andExpect(status().isCreated());
        mvc.perform(put("/api/users/{id}",id).header("Authorization",bearer(EDITOR)).contentType(MediaType.APPLICATION_JSON)
                .content(PAYLOAD.replace("new@example.invalid","updated@example.invalid"))).andExpect(status().isOk());
        mvc.perform(delete("/api/users/{id}",id).header("Authorization",bearer(EDITOR))).andExpect(status().isForbidden());
        assertEquals(2,users.count());
        assertEquals("updated@example.invalid",users.findById(id).orElseThrow().getEmail());
    }
    @Test void adminCanDelete() throws Exception {
        mvc.perform(delete("/api/users/{id}",id).header("Authorization",bearer(ADMIN))).andExpect(status().isOk());
        assertFalse(users.existsById(id));
    }
    @Test void allUnlistedEndpointsDeniedIncludingH2AndActuator() throws Exception {
        for(String path:new String[]{"/h2-console","/h2-console/","/actuator/env","/","/api/unknown"}) {
            mvc.perform(get(path).header("Authorization",bearer(ADMIN))).andExpect(status().isForbidden());
        }
        mvc.perform(patch("/api/users/{id}",id).header("Authorization",bearer(ADMIN))).andExpect(status().isForbidden());
    }
    @Test void credentialsDoNotPersistInSessionOrCookie() throws Exception {
        var result=mvc.perform(get("/api/users").header("Authorization",bearer(ADMIN)))
                .andExpect(status().isOk()).andExpect(header().doesNotExist("Set-Cookie")).andReturn();
        assertNull(result.getRequest().getSession(false));
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
    }
    @Test void crossOriginPreflightNotGranted() throws Exception {
        mvc.perform(options("/api/users").header("Origin","https://untrusted.example.invalid")
                .header("Access-Control-Request-Method","GET"))
                .andExpect(status().isUnauthorized()).andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
