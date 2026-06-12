package com.example.test;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// ruleid: spring-cors-wildcard
@CrossOrigin(origins = "*")
@RestController
public class BadCorsController {

    // ruleid: spring-cors-wildcard
    @CrossOrigin("*")
    @GetMapping("/api/data")
    public String getData() {
        return "data";
    }
}

// ok: spring-cors-wildcard
@CrossOrigin(origins = "https://trusted.example.com")
@RestController
class GoodCorsController {

    @GetMapping("/api/secure")
    public String getSecureData() {
        return "secure";
    }
}

class BadCorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // ruleid: spring-cors-wildcard
        registry.addMapping("/**").allowedOrigins("*");

        // ruleid: spring-cors-wildcard
        registry.addMapping("/api/**").allowedOriginPatterns("*");
    }
}

class GoodCorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // ok: spring-cors-wildcard
        registry.addMapping("/**").allowedOrigins("https://example.com");

        // ok: spring-cors-wildcard
        registry.addMapping("/api/**").allowedOrigins("https://app.example.com", "https://admin.example.com");
    }
}

class BadCorsConfigDirect {
    public void configure() {
        CorsConfiguration config = new CorsConfiguration();
        // ruleid: spring-cors-wildcard
        config.addAllowedOrigin("*");

        // ruleid: spring-cors-wildcard
        config.allowedOrigins("*");
    }
}
