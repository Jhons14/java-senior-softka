package com.global66.cuenta;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class CuentaServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void applicationStarts() {
        System.setProperty("spring.profiles.active", "test");
        CuentaServiceApplication.main(new String[]{});
    }
}