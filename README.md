<div align="center">

# Audit Spring Boot Starter

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Gradle](https://img.shields.io/badge/Gradle-8.x-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![AOP](https://img.shields.io/badge/Spring%20AOP-AspectJ-6DB33F?logo=spring&logoColor=white)](https://docs.spring.io/spring-framework/reference/core/aop.html)
[![Configuration Processor](https://img.shields.io/badge/Configuration%20Processor-Metadata-6DB33F?logo=spring&logoColor=white)](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#configuration-metadata)
[![JUnit 5](https://img.shields.io/badge/JUnit%205-Tests-25A162?logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**A drop-in Spring Boot Starter for method-level audit logging.** Annotate any method with `@Audited`, get who-when-what events with pluggable sinks (log by default, or your own DB/Kafka/Elastic).

**[Features](#-features)** • **[Architecture](#-architecture)** • **[Quick Start](#-quick-start)** • **[Configuration](#-configuration)** • **[Custom Sink](#-custom-audit-sink)** • **[Modules](#-modules)** • **[Tech Stack](#-tech-stack)**

</div>

---

## ✨ Features

| Feature | Description |
|--------|-------------|
| **Method-level audit** | Annotate methods with `@Audited`; every invocation is recorded with principal, action, timestamp, and optional context. |
| **Pluggable sink** | Default: structured log (SLF4J). Provide your own `AuditEventSink` bean to write to DB, Kafka, Elasticsearch, etc. |
| **Zero dependency on Spring Security** | Principal is resolved via reflection when Security is on the classpath; otherwise `"anonymous"`. No forced Security dependency. |
| **Rich context** | Optional `entityType`, `entityId` (from method parameter name), and configurable inclusion of arguments/result. |
| **Auto-configuration** | Enable/disable via `audit.enabled`; works out of the box with sensible defaults. |
| **Spring Boot 3 & Java 21** | Built with the latest LTS stack. |

---

## 🏗 Architecture

```mermaid
flowchart LR
    subgraph "Your app"
        Controller["@Audited method"]
    end
    subgraph "Starter"
        Aspect[AuditAspect]
        Sink[AuditEventSink]
    end
    subgraph "Output"
        Log[Log / DB / Kafka]
    end
    Controller -->|AOP| Aspect
    Aspect -->|record event| Sink
    Sink --> Log
```

**Flow:** When a method annotated with `@Audited` is invoked, the aspect intercepts the call, builds an `AuditEvent` (principal, action, context, optional args/result), and passes it to the configured `AuditEventSink`. The default sink writes a single line to the application log.

---

## 🚀 Quick Start

### 1. Add the dependency

**Gradle (Groovy):**
```groovy
implementation 'io.github.stanislavkrasilnikov:audit-spring-boot-starter:0.1.0-SNAPSHOT'
```

**Gradle (Kotlin DSL):**
```kotlin
implementation("io.github.stanislavkrasilnikov:audit-spring-boot-starter:0.1.0-SNAPSHOT")
```

**Maven:**
```xml
<dependency>
    <groupId>io.github.stanislavkrasilnikov</groupId>
    <artifactId>audit-spring-boot-starter</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

*(Until published to Maven Central, use a local build or include the project as a composite build.)*

### 2. (Optional) Enable in configuration

Audit is **on** by default. To disable:

```yaml
audit:
  enabled: false
```

### 3. Annotate your methods

```java
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Audited(action = "CREATE_ORDER", entityType = "Order", entityIdParameter = "orderId")
    @PostMapping("/{orderId}")
    public ResponseEntity<String> create(@PathVariable String orderId, @RequestBody String body) {
        return ResponseEntity.ok("created " + orderId);
    }

    @Audited(action = "GET_ORDER", entityType = "Order", entityIdParameter = "orderId")
    @GetMapping("/{orderId}")
    public ResponseEntity<String> get(@PathVariable String orderId) {
        return ResponseEntity.ok("order-" + orderId);
    }
}
```

### 4. Run and check logs

After a request, you'll see a line like:

```
AUDIT | principal=anonymous | action=CREATE_ORDER | method=...DemoController.create(...) | context={entityType=Order, entityId=123} | error=null
```

---

## ⚙️ Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `audit.enabled` | `true` | Turn the audit auto-configuration on or off. |
| `audit.include-arguments` | `false` | Include method arguments in the event (use with care for sensitive data). |
| `audit.include-result` | `false` | Include method return value in the event. |
| `audit.principal-source` | `spring-security` | How to resolve principal: `spring-security` (reflection when Security is present) or `anonymous`. |

---

## 🔌 Custom audit sink

Implement `AuditEventSink` and register it as a bean. The auto-configuration will use your bean instead of the default logger.

```java
@Component
public class DatabaseAuditSink implements AuditEventSink {

    private final AuditRepository repository;

    public DatabaseAuditSink(AuditRepository repository) {
        this.repository = repository;
    }

    @Override
    public void record(AuditEvent event) {
        repository.save(AuditEntity.from(event));
    }
}
```

---

## 📦 Modules

| Module | Purpose |
|--------|---------|
| **starter** | Thin dependency aggregator; add this to your app. |
| **autoconfigure** | Auto-configuration, `@Audited` aspect, `AuditProperties`, default `LoggingAuditEventSink`, and public API (`AuditEvent`, `Audited`, `AuditEventSink`). |
| **demo** | Sample Spring Boot app with a REST controller using `@Audited`; run with `./gradlew :demo:bootRun`. |

---

## 🛠 Tech Stack

| Technology | Role |
|------------|------|
| **Java 21** | Language & runtime. |
| **Spring Boot 3.2** | Application framework. |
| **Spring Boot Auto-configuration** | Starter and `AuditAutoConfiguration` with `@ConditionalOnProperty` / `@ConditionalOnMissingBean`. |
| **Spring AOP (AspectJ)** | `@Aspect` + `@Around("@annotation(audited)")` for intercepting `@Audited` methods. |
| **Configuration Processor** | IDE support for `audit.*` properties. |
| **Gradle 8.x** | Build (Kotlin DSL). |

---

## 🧪 Build & run demo

```bash
# Build all modules
./gradlew clean build

# Run the demo app (includes sample @Audited endpoints)
./gradlew :demo:bootRun
```

Then:

```bash
curl -X POST http://localhost:8080/api/orders/123 -H "Content-Type: text/plain" -d "{}"
curl http://localhost:8080/api/orders/456
```

Check the application logs for `AUDIT | ...` lines.

---

## License

[MIT](LICENSE)
