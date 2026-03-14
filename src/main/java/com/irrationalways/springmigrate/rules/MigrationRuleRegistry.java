package com.irrationalways.springmigrate.rules;

import com.irrationalways.springmigrate.rules.MigrationRule.MigrationCategory;
import com.irrationalways.springmigrate.rules.MigrationRule.Severity;
import com.irrationalways.springmigrate.rules.MigrationRule.VersionRange;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Registry of all known deterministic migration rules for Spring Boot 3.x → 4.0.
 * These cover the mechanical, well-documented breaking changes.
 */
public final class MigrationRuleRegistry {

    private MigrationRuleRegistry() {}

    private static final List<MigrationRule> RULES = List.of(

            // ── Security ──────────────────────────────────────────────

            new MigrationRule(
                    "SB4-SEC-001",
                    "SecurityFilterChain: authorizeHttpRequests() replaces authorizeRequests()",
                    "Spring Security in Boot 4 removes the deprecated authorizeRequests() DSL. "
                            + "Migrate to authorizeHttpRequests() which uses AuthorizationManager instead of AccessDecisionManager.",
                    MigrationCategory.SECURITY,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.BREAKING,
                    "https://docs.spring.io/spring-security/reference/migration/index.html"
            ),

            new MigrationRule(
                    "SB4-SEC-002",
                    "WebSecurityConfigurerAdapter removed — use SecurityFilterChain @Bean",
                    "WebSecurityConfigurerAdapter was deprecated in Spring Security 5.7 and removed in 6.x/Boot 3. "
                            + "If still present in your codebase, migrate to component-based SecurityFilterChain @Bean configuration.",
                    MigrationCategory.SECURITY,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.BREAKING,
                    "https://spring.io/blog/2022/02/21/spring-security-without-the-websecurityconfigureradapter"
            ),

            new MigrationRule(
                    "SB4-SEC-003",
                    "antMatchers/mvcMatchers/regexMatchers replaced with requestMatchers",
                    "The antMatchers(), mvcMatchers(), and regexMatchers() methods have been removed. "
                            + "Use requestMatchers() instead, which auto-selects the appropriate matcher.",
                    MigrationCategory.SECURITY,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.BREAKING,
                    null
            ),

            // ── Hibernate / JPA ───────────────────────────────────────

            new MigrationRule(
                    "SB4-HIB-001",
                    "Hibernate 7: implicit naming strategy changes",
                    "Spring Boot 4 upgrades to Hibernate 7.x which changes the default implicit naming strategy. "
                            + "Column and table names may change if you rely on implicit naming. "
                            + "Set spring.jpa.hibernate.naming.implicit-strategy explicitly to preserve behavior.",
                    MigrationCategory.API_CHANGE,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.BREAKING,
                    null
            ),

            new MigrationRule(
                    "SB4-HIB-002",
                    "jakarta.persistence.Query.getResultStream() replaces getResultList().stream()",
                    "Hibernate 7 optimizes getResultStream() for streaming large result sets. "
                            + "Consider migrating getResultList().stream() calls to getResultStream() for better memory efficiency.",
                    MigrationCategory.API_CHANGE,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.RECOMMENDED,
                    null
            ),

            // ── Properties ────────────────────────────────────────────

            new MigrationRule(
                    "SB4-PROP-001",
                    "spring.redis.* properties renamed to spring.data.redis.*",
                    "The spring.redis.* namespace was deprecated in Boot 3.0 and is removed in Boot 4.0. "
                            + "Rename all spring.redis.* properties to spring.data.redis.* in application.properties/yml.",
                    MigrationCategory.PROPERTIES,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.BREAKING,
                    null
            ),

            new MigrationRule(
                    "SB4-PROP-002",
                    "spring.flyway.* properties restructured",
                    "Several spring.flyway.* properties have been renamed or removed in Spring Boot 4. "
                            + "Review your Flyway configuration against the Boot 4 release notes.",
                    MigrationCategory.PROPERTIES,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.DEPRECATED,
                    null
            ),

            new MigrationRule(
                    "SB4-PROP-003",
                    "server.servlet.session.* properties reorganized",
                    "Session configuration properties have been reorganized under a cleaner namespace. "
                            + "Review and update any server.servlet.session.* properties.",
                    MigrationCategory.PROPERTIES,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.DEPRECATED,
                    null
            ),

            // ── API Changes ───────────────────────────────────────────

            new MigrationRule(
                    "SB4-API-001",
                    "Spring MVC: DefaultHandlerExceptionResolver removed",
                    "DefaultHandlerExceptionResolver is removed in Spring Framework 7 (Boot 4). "
                            + "Use ResponseEntityExceptionHandler or @ExceptionHandler with ProblemDetail instead.",
                    MigrationCategory.API_CHANGE,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.BREAKING,
                    null
            ),

            new MigrationRule(
                    "SB4-API-002",
                    "RestTemplate: exchange() deprecated in favor of RestClient",
                    "RestTemplate.exchange() and related methods are deprecated. "
                            + "Spring Boot 4 recommends migrating to RestClient (synchronous) or WebClient (reactive).",
                    MigrationCategory.API_CHANGE,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.DEPRECATED,
                    null
            ),

            new MigrationRule(
                    "SB4-API-003",
                    "Spring Batch: JobBuilderFactory and StepBuilderFactory removed",
                    "JobBuilderFactory and StepBuilderFactory were deprecated in Spring Batch 5.0 and removed in 5.2/Boot 4. "
                            + "Use JobBuilder and StepBuilder constructors with JobRepository directly.",
                    MigrationCategory.API_CHANGE,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.BREAKING,
                    null
            ),

            // ── Configuration ─────────────────────────────────────────

            new MigrationRule(
                    "SB4-CFG-001",
                    "spring.factories no longer supports auto-configuration registration",
                    "Auto-configuration classes must be registered in META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports. "
                            + "The spring.factories mechanism for auto-configs was deprecated in Boot 2.7 and is removed in Boot 4.",
                    MigrationCategory.CONFIGURATION,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.BREAKING,
                    null
            ),

            new MigrationRule(
                    "SB4-CFG-002",
                    "Observation API replaces Micrometer Tracing Bridge",
                    "Spring Boot 4 fully adopts the Observation API. If you're using micrometer-tracing bridges "
                            + "or legacy Sleuth-style configuration, migrate to the new Observation-based approach.",
                    MigrationCategory.CONFIGURATION,
                    VersionRange.SPRING_BOOT_3_TO_4,
                    Severity.RECOMMENDED,
                    null
            )
    );

    @NotNull
    public static List<MigrationRule> getAllRules() {
        return RULES;
    }

    @NotNull
    public static List<MigrationRule> getRulesForCategory(@NotNull MigrationCategory category) {
        return RULES.stream()
                .filter(r -> r.category() == category)
                .toList();
    }

    @NotNull
    public static List<MigrationRule> getBreakingRules() {
        return RULES.stream()
                .filter(r -> r.severity() == Severity.BREAKING)
                .toList();
    }
}
