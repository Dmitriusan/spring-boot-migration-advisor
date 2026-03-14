# Spring Boot Migration Advisor — IntelliJ IDEA Plugin

## Project Overview
IntelliJ IDEA plugin (`com.irrationalways.springmigrate`) that detects Spring Boot 3.x → 4.0 breaking changes at development time, with optional AI-powered migration advice.

## Architecture
- **Inspections**: `src/main/java/.../inspections/` — 6 inspections (4 Java + 1 properties + 1 file-level)
- **Rules**: `src/main/java/.../rules/` — deterministic migration rule registry (12 rules)
- **Scanner**: `src/main/java/.../scanner/` — Spring Boot version detection (Maven + Gradle)
- **Advisor**: `src/main/java/.../advisor/` — AI integration (OpenAI/Anthropic/custom)
- **Registration**: `src/main/resources/META-INF/plugin.xml` (main) + `properties-inspections.xml` (optional)
- **Inspection docs**: `src/main/resources/inspectionDescriptions/*.html`

## Key Design Decisions
- Properties plugin dependency is optional — plugin works without it
- AI API key stored in IntelliJ PasswordSafe (OS keychain), never in plain XML
- AI never modifies code — preview/advice only
- All inspections work without AI (zero network, zero config)

## Build & Test
```bash
./gradlew test              # run tests
./gradlew buildPlugin       # build distributable ZIP
./gradlew runIde            # run IDE sandbox with plugin
./gradlew verifyPlugin      # validate plugin structure
```

## Test Conventions
- Tests use `LightJavaCodeInsightFixtureTestCase` with inline source and `<error>`/`<warning>` markers
- Shared stubs in `src/test/java/.../TestStubs.java`
- Pattern: `setUp()` adds stubs + enables one inspection, then `checkHighlighting(...)`

## Gotchas
- `gradle.properties` enables configuration cache — avoid task logic that breaks cacheability
- Target IDE: IntelliJ 2024.3–2025.3 (builds 243–253.*) — keep APIs compatible
- Warning/error message strings in tests are exact-match — wording changes break tests
- Properties inspection only runs when Properties plugin is installed (optional dependency)
