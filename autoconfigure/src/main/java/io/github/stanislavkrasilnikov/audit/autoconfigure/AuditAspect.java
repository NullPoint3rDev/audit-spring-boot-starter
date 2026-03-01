package io.github.stanislavkrasilnikov.audit.autoconfigure;

import io.github.stanislavkrasilnikov.audit.AuditEvent;
import io.github.stanislavkrasilnikov.audit.AuditEventSink;
import io.github.stanislavkrasilnikov.audit.Audited;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Aspect
public class AuditAspect {

    private final AuditEventSink sink;
    private final AuditProperties properties;

    public AuditAspect(AuditEventSink sink, AuditProperties properties) {
        this.sink = sink;
        this.properties = properties;
    }

    @Around("@annotation(audited)")
    public Object aroundAudited(ProceedingJoinPoint pjp, Audited audited) throws Throwable {
        if (!properties.isEnabled()) {
            return pjp.proceed();
        }

        String action = audited.action().isEmpty() ? pjp.getSignature().getName() : audited.action();
        String methodSignature = pjp.getSignature().toString();
        Map<String, Object> context = buildContext(pjp, audited);

        Object result = null;
        Throwable thrown = null;
        try {
            result = pjp.proceed();
            return result;
        } catch (Throwable t) {
            thrown = t;
            throw t;
        } finally {
            AuditEvent event = AuditEvent.builder()
                    .principal(resolvePrincipal())
                    .timestamp(Instant.now())
                    .action(action)
                    .methodSignature(methodSignature)
                    .context(context)
                    .arguments(properties.isIncludeArguments() ? pjp.getArgs() : null)
                    .result(properties.isIncludeResult() ? result : null)
                    .errorMessage(thrown != null ? thrown.getMessage() : null)
                    .build();
            sink.record(event);
        }
    }

    private String resolvePrincipal() {
        if ("anonymous".equalsIgnoreCase(properties.getPrincipalSource())) {
            return "anonymous";
        }
        try {
            Class<?> holderClass = Class.forName("org.springframework.security.core.context.SecurityContextHolder");
            Object context = holderClass.getMethod("getContext").invoke(null);
            if (context == null) return "anonymous";
            Object auth = context.getClass().getMethod("getAuthentication").invoke(context);
            if (auth == null) return "anonymous";
            Boolean authenticated = (Boolean) auth.getClass().getMethod("isAuthenticated").invoke(auth);
            if (authenticated == null || !authenticated) return "anonymous";
            Object principal = auth.getClass().getMethod("getPrincipal").invoke(auth);
            if (principal == null) return "anonymous";
            Object name = auth.getClass().getMethod("getName").invoke(auth);
            return name != null ? name.toString() : "anonymous";
        } catch (Exception e) {
            return "anonymous";
        }
    }

    private Map<String, Object> buildContext(ProceedingJoinPoint pjp, Audited audited) {
        Map<String, Object> context = new HashMap<>();
        if (audited.entityType() != null && !audited.entityType().isEmpty()) {
            context.put("entityType", audited.entityType());
        }
        if (audited.entityIdParameter() != null && !audited.entityIdParameter().isEmpty()) {
            Object entityId = getEntityIdFromParameter(pjp, audited.entityIdParameter());
            if (entityId != null) {
                context.put("entityId", entityId);
            }
        }
        return context;
    }

    private Object getEntityIdFromParameter(ProceedingJoinPoint pjp, String paramName) {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        String[] names = sig.getParameterNames();
        Object[] args = pjp.getArgs();
        for (int i = 0; i < names.length; i++) {
            if (paramName.equals(names[i]) && i < args.length) {
                return args[i];
            }
        }
        return null;
    }
}
