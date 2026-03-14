# Changelog

All notable changes to Spring Boot Migration Advisor will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [0.1.0] - 2026-03-14

### Added
- 6 inspections for Spring Boot 3.x → 4.0 migration:
  - Deprecated Spring Security DSL (authorizeRequests, antMatchers, mvcMatchers)
  - WebSecurityConfigurerAdapter removal
  - Deprecated/renamed application.properties (spring.redis.* → spring.data.redis.*)
  - spring.factories auto-configuration removal
  - RestTemplate method deprecations (exchange, getForObject, etc.)
  - Spring Batch JobBuilderFactory/StepBuilderFactory removal
- 13 deterministic migration rules covering Security, Hibernate 7, properties, API changes, and configuration
- AI migration advisor with OpenAI, Anthropic, and custom endpoint support
- API key stored securely in OS credential store (never in plain text)
- Spring Boot version auto-detection for Maven and Gradle projects
- 6 inspection description HTML files for Settings > Inspections
- 40x40 SVG plugin icon
