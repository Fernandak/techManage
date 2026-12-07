package com.techmanage;

import com.techmanage.security.TestCredentials;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.util.UUID;

@SpringBootTest
class TechManageApplicationTests {
    private static final String DATABASE = "jdbc:h2:mem:techmanage_context_" + UUID.randomUUID();

    @DynamicPropertySource
    static void isolatedDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DATABASE);
        TestCredentials.configure(registry);
    }


	@Test
	void contextLoads() {
	}

}
