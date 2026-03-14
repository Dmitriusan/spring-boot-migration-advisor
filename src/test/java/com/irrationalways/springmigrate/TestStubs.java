package com.irrationalways.springmigrate;

import com.intellij.testFramework.fixtures.JavaCodeInsightTestFixture;

/**
 * Shared test stubs for Spring Boot Migration Advisor tests.
 */
public final class TestStubs {

    private TestStubs() {}

    /** Spring Security stubs for testing Security DSL inspections */
    public static void addSecurityStubs(JavaCodeInsightTestFixture fixture) {
        fixture.addClass("""
                package org.springframework.security.config.annotation.web.builders;
                public class HttpSecurity {
                    public HttpSecurity authorizeRequests() { return this; }
                    public HttpSecurity authorizeHttpRequests() { return this; }
                    public HttpSecurity antMatchers(String... patterns) { return this; }
                    public HttpSecurity mvcMatchers(String... patterns) { return this; }
                    public HttpSecurity requestMatchers(String... patterns) { return this; }
                    public HttpSecurity authenticated() { return this; }
                }
                """);
        fixture.addClass("""
                package org.springframework.security.config.annotation.web.configuration;
                public abstract class WebSecurityConfigurerAdapter {
                    protected void configure(
                        org.springframework.security.config.annotation.web.builders.HttpSecurity http
                    ) throws Exception {}
                }
                """);
        fixture.addClass("""
                package org.springframework.context.annotation;
                public @interface Configuration {}
                """);
        fixture.addClass("""
                package org.springframework.context.annotation;
                public @interface Bean {}
                """);
    }

    /** RestTemplate stub */
    public static void addRestTemplateStub(JavaCodeInsightTestFixture fixture) {
        fixture.addClass("""
                package org.springframework.web.client;
                public class RestTemplate {
                    public Object exchange(String url, Object method, Object entity, Class<?> type) { return null; }
                    public Object getForObject(String url, Class<?> type) { return null; }
                    public Object getForEntity(String url, Class<?> type) { return null; }
                    public Object postForObject(String url, Object request, Class<?> type) { return null; }
                    public Object postForEntity(String url, Object request, Class<?> type) { return null; }
                    public void put(String url, Object request) {}
                    public void delete(String url) {}
                }
                """);
    }

    /** Spring Batch factory stubs */
    public static void addBatchStubs(JavaCodeInsightTestFixture fixture) {
        fixture.addClass("""
                package org.springframework.batch.core.configuration.annotation;
                public class JobBuilderFactory {
                    public Object get(String name) { return null; }
                }
                """);
        fixture.addClass("""
                package org.springframework.batch.core.configuration.annotation;
                public class StepBuilderFactory {
                    public Object get(String name) { return null; }
                }
                """);
    }
}
