package com.cloudwatchlite.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Lets the React dev server (or any configured origin) call the REST API from the browser. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final MonitoringProperties properties;

    public WebConfig(MonitoringProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = properties.getCors().getAllowedOrigins().toArray(new String[0]);
        registry.addMapping("/api/**")
                .allowedOrigins(origins)
                .allowedMethods("GET", "PUT", "OPTIONS");
    }
}
