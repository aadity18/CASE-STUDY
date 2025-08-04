package com.hms;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class NotificationServiceApplicationTests {

    /**
     * This test ensures that the Spring application context loads successfully.
     * It is intentionally left empty because any failure to load the context
     * will cause this test to fail.
     */
    @Test
    void contextLoads() {
        // No implementation needed
    }

    @Test
    void sampleTest() {
        // Example test case
        assertTrue(1 + 1 == 2, "Basic math should work");
    }
}
