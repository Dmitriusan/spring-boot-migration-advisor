package com.irrationalways.springmigrate.inspections;

import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;
import com.irrationalways.springmigrate.TestStubs;

public class WebSecurityConfigurerAdapterInspectionTest extends LightJavaCodeInsightFixtureTestCase {

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        TestStubs.addSecurityStubs(myFixture);
        myFixture.enableInspections(new WebSecurityConfigurerAdapterInspection());
    }

    public void testExtendsAdapterDetected() {
        myFixture.configureByText("SecurityConfig.java", """
                import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
                import org.springframework.context.annotation.Configuration;

                @Configuration
                public class <error descr="WebSecurityConfigurerAdapter is removed in Spring Boot 3+/4. Migrate to component-based SecurityFilterChain @Bean configuration.">SecurityConfig</error> extends WebSecurityConfigurerAdapter {
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }

    public void testNoAdapterNoWarning() {
        myFixture.configureByText("SecurityConfig.java", """
                import org.springframework.context.annotation.Configuration;

                @Configuration
                public class SecurityConfig {
                }
                """);
        myFixture.checkHighlighting(true, false, false, true);
    }
}
