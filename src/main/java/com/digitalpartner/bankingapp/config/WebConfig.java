package com.digitalpartner.bankingapp.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Only relevant for local-disk signature storage (dev/test) — the render
// profile serves signatures directly from Cloudinary's CDN instead.
@Configuration
@Profile("!render")
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serves files from ${user.home}/smart-banking-uploads/ at /signatures/**
        registry.addResourceHandler("/signatures/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }
}