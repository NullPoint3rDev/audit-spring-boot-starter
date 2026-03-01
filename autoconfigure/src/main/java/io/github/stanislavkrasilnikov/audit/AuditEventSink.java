package io.github.stanislavkrasilnikov.audit;

public interface AuditEventSink {
    void record(AuditEvent event);
}
