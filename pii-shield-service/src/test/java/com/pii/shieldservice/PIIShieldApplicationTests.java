package com.pii.shieldservice;

import com.pii.shieldservice.domain.PIIService;
import com.pii.shieldservice.web.PIIShieldController;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PIIShieldApplicationTests {

    @Autowired
    private PIIShieldController piiShieldController;

    @Autowired
    private PIIService piiService;

    @Test
    @DisplayName("the application context loads with the core beans wired")
    void contextLoads() {
        assertThat(piiShieldController).isNotNull();
        assertThat(piiService).isNotNull();
    }

}
