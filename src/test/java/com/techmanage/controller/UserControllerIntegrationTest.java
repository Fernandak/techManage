package com.techmanage.controller;

import com.techmanage.security.TestCredentials;

import com.techmanage.entity.User;
import com.techmanage.entity.UserType;
import com.techmanage.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.util.UUID;
import java.util.Map;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerIntegrationTest {
    private static final String DATABASE = "jdbc:h2:mem:techmanage_integration_" + UUID.randomUUID();

    @DynamicPropertySource
    static void isolatedDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DATABASE);
        TestCredentials.configure(registry);
    }



    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clearDatabase() {
        userRepository.deleteAll();
        restTemplate.getRestTemplate().setInterceptors(java.util.List.of((request,body,execution) -> {
            request.getHeaders().setBearerAuth(TestCredentials.ADMIN);
            return execution.execute(request,body);
        }));
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port + "/api/users";
    }

    @Test
    void testCreateGetAndDeleteUser() {
        //Criando novo usuário
        User newUser = new User();
        newUser.setFullName("Carlos Souza");
        newUser.setEmail("carlos@example.com");
        newUser.setPhone("+55 11 95555-1234");
        newUser.setBirthDate(LocalDate.of(1992, 2, 20));
        newUser.setUserType(UserType.VIEWER);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<User> request = new HttpEntity<>(newUser, headers);

        //POST
        ResponseEntity<User> postResponse = restTemplate.postForEntity(baseUrl(), request, User.class);
        assertEquals(HttpStatus.CREATED, postResponse.getStatusCode());
        assertNotNull(postResponse.getHeaders().getLocation());
        assertNotNull(postResponse.getBody());
        Long userId = postResponse.getBody().getId();
        assertNotNull(userId);

        //GET by ID
        ResponseEntity<User> getResponse = restTemplate.getForEntity(baseUrl() + "/" + userId, User.class);
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals("Carlos Souza", getResponse.getBody().getFullName());

        //DELETE
        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                baseUrl() + "/" + userId,
                HttpMethod.DELETE,
                null,
                String.class
        );
        assertEquals(HttpStatus.OK, deleteResponse.getStatusCode());
        assertEquals("Usuário deletado com sucesso", deleteResponse.getBody());
    }
    @Test
    void testGetAllUsers() {
        ResponseEntity<User[]> response = restTemplate.getForEntity(baseUrl(), User[].class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testUpdateUser() {
        //Criação do usuário para atualizar
        User newUser = new User();
        newUser.setFullName("Maria Lima");
        newUser.setEmail("maria@example.com");
        newUser.setPhone("+55 11 91111-2222");
        newUser.setBirthDate(LocalDate.of(1990, 3, 10));
        newUser.setUserType(UserType.EDITOR);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<User> request = new HttpEntity<>(newUser, headers);
        ResponseEntity<User> postResponse = restTemplate.postForEntity(baseUrl(), request, User.class);
        assertEquals(HttpStatus.CREATED, postResponse.getStatusCode());
        Long userId = postResponse.getBody().getId();

        //Dados atualizados
        newUser.setFullName("Maria Lima Atualizada");
        newUser.setEmail("mariaatualizada@example.com");
        HttpEntity<User> updateRequest = new HttpEntity<>(newUser, headers);

        //PUT
        ResponseEntity<User> putResponse = restTemplate.exchange(
                baseUrl() + "/" + userId,
                HttpMethod.PUT,
                updateRequest,
                User.class
        );

        assertEquals(HttpStatus.OK, putResponse.getStatusCode());
        assertEquals("Maria Lima Atualizada", putResponse.getBody().getFullName());
        assertEquals("mariaatualizada@example.com", putResponse.getBody().getEmail());
    }

    @Test
    void rejectsInvalidRequestWithoutPersistingUser() {
        long before = userRepository.count();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        var request = new HttpEntity<>(Map.of("fullName", "", "email", "invalid"), headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(baseUrl(), request, Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("fullName"));
        assertTrue(response.getBody().containsKey("email"));
        assertEquals(before, userRepository.count());
    }

    @Test
    void returnsNotFoundForAbsentUser() {
        ResponseEntity<Map> response = restTemplate.getForEntity(baseUrl() + "/" + Long.MAX_VALUE, Map.class);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("erro"));
    }
}
