package com.pii.shieldservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public final class HomeController {

    /**
     * Returns a welcome greeting for the PII service.
     *
     * @return a greeting message
     */
    @GetMapping("/")
    public String getGreeting() {
        return "Welcome to the PII service!";
    }

}
