# Spring Boot Migration Advisor

IntelliJ IDEA plugin that catches Spring Boot 3.x → 4.0 breaking changes at development time. Combines deterministic inspections for known migration patterns with optional AI-powered advice for ambiguous cases.

## Inspections (6)

| Inspection | Severity | What It Catches |
|---|---|---|
| **Deprecated Security DSL** | Error | `authorizeRequests()`, `antMatchers()`, `mvcMatchers()` — removed in Security 7 |
| **WebSecurityConfigurerAdapter** | Error | Extending removed adapter class — use `SecurityFilterChain` @Bean |
| **Deprecated properties** | Error | `spring.redis.*` and other renamed/removed properties |
| **spring.factories auto-config** | Error | Auto-config in spring.factories — use AutoConfiguration.imports |
| **RestTemplate deprecations** | Warning | `exchange()`, `getForObject()`, etc. — use RestClient |
| **Spring Batch factory removal** | Error | `JobBuilderFactory`, `StepBuilderFactory` — use direct constructors |

## Migration Rules (13)

Deterministic rules covering:
- **Security**: authorizeRequests → authorizeHttpRequests, antMatchers → requestMatchers, WebSecurityConfigurerAdapter removal
- **Hibernate 7**: implicit naming strategy changes, getResultStream optimization
- **Properties**: spring.redis.* namespace, Flyway, session configuration
- **APIs**: DefaultHandlerExceptionResolver removal, RestTemplate deprecation, Spring Batch factories
- **Configuration**: spring.factories removal, Observation API adoption

## AI Migration Advisor (optional)

Connect your own AI provider for advice on ambiguous migration decisions:
- **Supported providers**: OpenAI, Anthropic, any OpenAI-compatible endpoint (Ollama, etc.)
- **Preview-only**: AI suggests changes but never modifies your code
- **Privacy**: Code sent only to your chosen AI provider. No IrrationalWays servers involved.
- **Secure storage**: API key stored in your OS keychain (macOS Keychain, Linux Secret Service, Windows Credential Manager) — never in plain text on disk

## Requirements

- IntelliJ IDEA 2024.3 or later (builds 243 through 253.*)

## Building from Source

```bash
./gradlew buildPlugin
```

The built plugin ZIP will be in `build/distributions/`.

To run a development instance of IntelliJ with the plugin loaded:

```bash
./gradlew runIde
```

## Technical Details

- Built with IntelliJ Plugin SDK and Gradle (`org.jetbrains.intellij.platform` plugin 2.x)
- Uses PSI (Program Structure Interface) for Java code analysis
- Properties inspection uses the Properties plugin (optional dependency)
- AI advisor uses Java's built-in HttpClient — no additional dependencies for network
- API key security via IntelliJ's PasswordSafe / CredentialStore API

## License

MIT License. See [LICENSE](LICENSE) for details.
