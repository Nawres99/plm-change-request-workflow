package com.nawres.plm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class PlmChangeRequestWorkflowApplicationTests {

    @Test
    void contextLoads() {
        // Boots the application context against H2. If wiring is broken this fails.
    }
}
