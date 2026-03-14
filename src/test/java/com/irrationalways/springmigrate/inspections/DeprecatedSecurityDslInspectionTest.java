package com.irrationalways.springmigrate.inspections;

import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;
import com.irrationalways.springmigrate.TestStubs;

public class DeprecatedSecurityDslInspectionTest extends LightJavaCodeInsightFixtureTestCase {

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        TestStubs.addSecurityStubs(myFixture);
        myFixture.enableInspections(new DeprecatedSecurityDslInspection());
    }

    public void testAuthorizeRequestsDetected() {
        myFixture.configureByText("SecurityConfig.java", """
                import org.springframework.security.config.annotation.web.builders.HttpSecurity;

                public class SecurityConfig {
                    void configure(HttpSecurity http) {
                        http.<error descr="authorizeRequests() is removed in Spring Boot 4 — use authorizeHttpRequests() instead.">authorizeRequests</error>();
                    }
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }

    public void testAntMatchersDetected() {
        myFixture.configureByText("SecurityConfig.java", """
                import org.springframework.security.config.annotation.web.builders.HttpSecurity;

                public class SecurityConfig {
                    void configure(HttpSecurity http) {
                        http.<error descr="antMatchers() is removed in Spring Boot 4 — use requestMatchers() instead.">antMatchers</error>("/api/**");
                    }
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }

    public void testAuthorizeHttpRequestsNoWarning() {
        myFixture.configureByText("SecurityConfig.java", """
                import org.springframework.security.config.annotation.web.builders.HttpSecurity;

                public class SecurityConfig {
                    void configure(HttpSecurity http) {
                        http.authorizeHttpRequests();
                    }
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }

    public void testRequestMatchersNoWarning() {
        myFixture.configureByText("SecurityConfig.java", """
                import org.springframework.security.config.annotation.web.builders.HttpSecurity;

                public class SecurityConfig {
                    void configure(HttpSecurity http) {
                        http.requestMatchers("/api/**");
                    }
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }
}
