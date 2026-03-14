package com.irrationalways.springmigrate.inspections;

import com.intellij.codeInspection.LocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.lang.properties.psi.PropertiesFile;
import com.intellij.lang.properties.psi.Property;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Detects deprecated/removed Spring Boot properties in application.properties files.
 * These properties are renamed or removed in Spring Boot 4.
 */
public class DeprecatedPropertyInspection extends LocalInspectionTool {

    private static final Map<String, String> RENAMED_PROPERTIES = Map.ofEntries(
            // Redis namespace migration (deprecated in 3.0, removed in 4.0)
            Map.entry("spring.redis.host", "spring.data.redis.host"),
            Map.entry("spring.redis.port", "spring.data.redis.port"),
            Map.entry("spring.redis.password", "spring.data.redis.password"),
            Map.entry("spring.redis.database", "spring.data.redis.database"),
            Map.entry("spring.redis.url", "spring.data.redis.url"),
            Map.entry("spring.redis.timeout", "spring.data.redis.timeout"),
            Map.entry("spring.redis.connect-timeout", "spring.data.redis.connect-timeout"),
            Map.entry("spring.redis.lettuce.pool.max-active", "spring.data.redis.lettuce.pool.max-active"),
            Map.entry("spring.redis.lettuce.pool.max-idle", "spring.data.redis.lettuce.pool.max-idle"),
            Map.entry("spring.redis.lettuce.pool.min-idle", "spring.data.redis.lettuce.pool.min-idle"),
            Map.entry("spring.redis.jedis.pool.max-active", "spring.data.redis.jedis.pool.max-active"),
            Map.entry("spring.redis.sentinel.master", "spring.data.redis.sentinel.master"),
            Map.entry("spring.redis.sentinel.nodes", "spring.data.redis.sentinel.nodes"),
            Map.entry("spring.redis.cluster.nodes", "spring.data.redis.cluster.nodes"),

            // Elasticsearch
            Map.entry("spring.elasticsearch.rest.uris", "spring.elasticsearch.uris"),

            // Flyway
            Map.entry("spring.flyway.check-location", "spring.flyway.fail-on-missing-locations")
    );

    @Override
    public @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
        PsiFile file = holder.getFile();
        if (!(file instanceof PropertiesFile propertiesFile)) {
            return PsiElementVisitor.EMPTY_VISITOR;
        }

        return new PsiElementVisitor() {
            @Override
            public void visitFile(@NotNull PsiFile file) {
                for (var property : propertiesFile.getProperties()) {
                    if (property instanceof Property prop) {
                        String key = prop.getKey();
                        if (key == null) continue;

                        // Check exact match
                        String replacement = RENAMED_PROPERTIES.get(key);
                        if (replacement != null) {
                            holder.registerProblem(
                                    prop.getFirstChild(),
                                    "Property '" + key + "' is removed in Spring Boot 4. "
                                            + "Rename to '" + replacement + "'."
                            );
                            continue;
                        }

                        // Check prefix match for spring.redis.*
                        if (key.startsWith("spring.redis.")) {
                            String suggestedKey = key.replaceFirst("^spring\\.redis\\.", "spring.data.redis.");
                            holder.registerProblem(
                                    prop.getFirstChild(),
                                    "Property '" + key + "' uses deprecated spring.redis.* namespace. "
                                            + "Rename to '" + suggestedKey + "' for Spring Boot 4."
                            );
                        }
                    }
                }
            }
        };
    }
}
