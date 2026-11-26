package com.hoanganh.baitap3.config;

import org.sitemesh.builder.SiteMeshFilterBuilder;
import org.sitemesh.config.ConfigurableSiteMeshFilter;
import org.sitemesh.webapp.DispatchMode;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.servlet.DispatcherType;

@Configuration
public class SiteMeshConfig {

    @Bean
    public FilterRegistrationBean<ConfigurableSiteMeshFilter> siteMeshFilter() {
        FilterRegistrationBean<ConfigurableSiteMeshFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new ConfigurableSiteMeshFilter() {
            @Override
            protected void applyCustomConfiguration(SiteMeshFilterBuilder builder) {
                builder.setDispatchMode(DispatchMode.INCLUDE);

                builder.addExcludedPath("/api/*")
                        .addExcludedPath("/image")
                        .addExcludedPath("/image/*")
                        .addExcludedPath("/video/stream")
                        .addExcludedPath("/video/stream/*")
                        .addExcludedPath("/templates/*")
                        .addExcludedPath("/assets/*")
                        .addExcludedPath("/css/*")
                        .addExcludedPath("/js/*")
                        .addExcludedPath("/static/*");

                builder.addDecoratorPath("/login", "/login.jsp")
                        .addDecoratorPath("/register", "/login.jsp")
                        .addDecoratorPath("/forgot-password", "/login.jsp")
                        .addDecoratorPath("/reset-password", "/login.jsp")
                        .addDecoratorPath("/verify-otp", "/login.jsp");

                builder.addDecoratorPath("/admin/*", "/admin.jsp");
                builder.addDecoratorPath("/*", "/web.jsp");
            }
        });

        registration.addUrlPatterns("/*");
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setOrder(1);
        return registration;
    }
}