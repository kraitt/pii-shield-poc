package com.pii.shieldservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public final class PIIShieldApplication {

    private PIIShieldApplication() {
    }

    static void main(final String[] args) {
        SpringApplication.run(PIIShieldApplication.class, args);
    }

}
