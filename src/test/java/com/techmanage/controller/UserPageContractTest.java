package com.techmanage.controller;

import com.techmanage.security.TestCredentials;

import com.techmanage.entity.User;
import com.techmanage.entity.UserType;
import com.techmanage.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserPageContractTest {
    private static final String DB = "jdbc:h2:mem:techmanage_page_" + UUID.randomUUID();
    @DynamicPropertySource static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DB);
        TestCredentials.configure(registry);
    }

    MockMvc mvc;
    @Autowired org.springframework.web.context.WebApplicationContext context;
    @Autowired UserRepository repository;
    @BeforeEach void clear() {
        repository.deleteAll();
        mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context)
                .apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity())
                .defaultRequest(get("/").header("Authorization","Bearer "+TestCredentials.ADMIN))
                .build();
    }

    private User create(String email) {
        User user = new User();
        user.setFullName("Synthetic User");
        user.setEmail(email);
        user.setPhone("+55 11 99999-9999");
        user.setBirthDate(LocalDate.of(1990, 1, 1));
        user.setUserType(UserType.VIEWER);
        return repository.save(user);
    }

    @Test void pagesHaveStableOrderingAndMetadata() throws Exception {
        User first = create("first@example.invalid");
        User second = create("second@example.invalid");
        mvc.perform(get("/api/users/page").param("page", "0").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(first.getId()))
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.totalPages").value(2));
        mvc.perform(get("/api/users/page").param("page", "1").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(second.getId()));
    }

    @Test void emptyPageHasStableContract() throws Exception {
        mvc.perform(get("/api/users/page")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(0)).andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test void invalidPageLimitsAreRejected() throws Exception {
        mvc.perform(get("/api/users/page").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/users/page").param("page", "10001")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/users/page").param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/users/page").param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/users/page").param("page", "invalid")).andExpect(status().isBadRequest());
    }

    @Test void malformedJsonReturns400WithoutPersistence() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erro").value("Requisição inválida."));
        assertEquals(0L, repository.count());
    }

    @Test void suppliedIdCannotOverwriteExistingUserOnCreation() throws Exception {
        User existing = create("existing@example.invalid");
        String request = """
                {"id":%d,"fullName":"New Synthetic User","email":"new@example.invalid",
                "phone":"+55 11 99999-9999","birthDate":"1990-01-01","userType":"VIEWER"}
                """.formatted(existing.getId());
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new@example.invalid"));
        assertEquals(2L, repository.count());
        assertEquals("existing@example.invalid", repository.findById(existing.getId()).orElseThrow().getEmail());
    }

    @Test void httpRepresentationsKeepExactlyTheSixPublicFieldsAndIgnoreBodyIdOnUpdate() throws Exception {
        User existing = create("existing@example.invalid");
        String body = """
                {"id":999999,"fullName":"Updated Synthetic User","email":"updated@example.invalid",
                "phone":"+55 11 99999-9999","birthDate":"1990-01-01","userType":"VIEWER"}
                """;
        String expected = """
                {"id":%d,"fullName":"Updated Synthetic User","email":"updated@example.invalid",
                "phone":"+55 11 99999-9999","birthDate":"1990-01-01","userType":"VIEWER"}
                """.formatted(existing.getId());
        var strict = org.springframework.test.json.JsonCompareMode.STRICT;
        mvc.perform(put("/api/users/{id}", existing.getId())
                .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(content().json(expected, strict));
        mvc.perform(get("/api/users/{id}", existing.getId()))
                .andExpect(status().isOk()).andExpect(content().json(expected, strict));
        mvc.perform(get("/api/users"))
                .andExpect(status().isOk()).andExpect(content().json("[" + expected + "]", strict));
        mvc.perform(get("/api/users/page"))
                .andExpect(status().isOk()).andExpect(content().json(
                        "{\"content\":[" + expected + "],\"page\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1}", strict));
        assertEquals(1L, repository.count());
        assertEquals("updated@example.invalid", repository.findById(existing.getId()).orElseThrow().getEmail());
    }
}
