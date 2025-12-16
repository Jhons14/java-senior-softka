package com.global66.cliente;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ClienteServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void applicationStarts() {
        System.setProperty("spring.profiles.active", "test");
        ClienteServiceApplication.main(new String[]{});
    }
}