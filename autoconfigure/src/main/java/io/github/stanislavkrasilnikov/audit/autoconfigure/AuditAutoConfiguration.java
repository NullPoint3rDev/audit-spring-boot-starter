package io.github.stanislavkrasilnikov.audit.autoconfigure;

import io.github.stanislavkrasilnikov.audit.AuditEventSink;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnProperty(name = "audit.enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(AuditProperties.class)
public class AuditAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(AuditEventSink.class)
    public AuditEventSink auditEventSink() {
        return new LoggingAuditEventSink();
    }

    @Bean
    public AuditAspect auditAspect(AuditEventSink sink, AuditProperties properties) {
        return new AuditAspect(sink, properties);
    }
}
