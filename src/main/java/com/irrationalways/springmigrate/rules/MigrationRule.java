package com.irrationalways.springmigrate.rules;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A single deterministic migration rule. Each rule represents a known
 * pattern that must change between Spring Boot major versions.
 */
public record MigrationRule(
        @NotNull String id,
        @NotNull String title,
        @NotNull String description,
        @NotNull MigrationCategory category,
        @NotNull VersionRange applicableTo,
        @NotNull Severity severity,
        @Nullable String documentationUrl
) {

    public enum Severity {
        /** Compilation error — must fix before upgrading. */
        BREAKING,
        /** Deprecated API — works now but will break in next version. */
        DEPRECATED,
        /** Recommended improvement for the new version. */
        RECOMMENDED
    }

    public enum MigrationCategory {
        NAMESPACE,
        SECURITY,
        PROPERTIES,
        DEPENDENCY,
        API_CHANGE,
        CONFIGURATION
    }

    public record VersionRange(@NotNull String from, @NotNull String to) {
        public static VersionRange SPRING_BOOT_3_TO_4 = new VersionRange("3.x", "4.0");
    }
}
