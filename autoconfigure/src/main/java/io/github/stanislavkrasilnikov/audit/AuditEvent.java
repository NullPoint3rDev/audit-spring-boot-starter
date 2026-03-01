package io.github.stanislavkrasilnikov.audit;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

public record AuditEvent(
        String principal,
        Instant timestamp,
        String action,
        String methodSignature,
        Map<String, Object> context,
        Object[] arguments,
        Object result,
        String errorMessage
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String principal;
        private Instant timestamp;
        private String action;
        private String methodSignature;
        private Map<String, Object> context = Map.of();
        private Object[] arguments;
        private Object result;
        private String errorMessage;

        public Builder principal(String principal) { this.principal = principal; return this; }
        public Builder timestamp(Instant timestamp) { this.timestamp = timestamp; return this; }
        public Builder action(String action) { this.action = action; return this; }
        public Builder methodSignature(String methodSignature) { this.methodSignature = methodSignature; return this; }
        public Builder context(Map<String, Object> context) { this.context = context != null ? context : Map.of(); return this; }
        public Builder arguments(Object[] arguments) { this.arguments = arguments; return this; }
        public Builder result(Object result) { this.result = result; return this; }
        public Builder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }

        public AuditEvent build() {
            return new AuditEvent(
                    principal, timestamp, action, methodSignature,
                    Collections.unmodifiableMap(context),
                    arguments, result, errorMessage
            );
        }
    }
}
