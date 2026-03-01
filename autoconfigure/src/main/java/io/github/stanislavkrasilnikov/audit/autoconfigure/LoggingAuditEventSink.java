package io.github.stanislavkrasilnikov.audit.autoconfigure;

import io.github.stanislavkrasilnikov.audit.AuditEvent;
import io.github.stanislavkrasilnikov.audit.AuditEventSink;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggingAuditEventSink implements AuditEventSink {

    private static final Logger log = LoggerFactory.getLogger(LoggingAuditEventSink.class);


    @Override
    public void record(AuditEvent event) {
        if(log.isInfoEnabled()) {
            log.info("AUDIT | principal={} | action={} | method={} | context={} | error={}",
                    event.principal(),
                    event.action(),
                    event.methodSignature(),
                    event.context(),
                    event.errorMessage());
        }
    }
}
