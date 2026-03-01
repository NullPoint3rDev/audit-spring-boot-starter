package io.github.stanislavkrasilnikov.audit.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "audit")
public class AuditProperties {

    private boolean enabled = true;
    private boolean includeArguments = false;
    private boolean includeResult = false;
    private String principalSource = "spring-security";

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isIncludeArguments() { return includeArguments; }
    public void setIncludeArguments(boolean includeArguments) { this.includeArguments = includeArguments; }
    public boolean isIncludeResult() { return includeResult; }
    public void setIncludeResult(boolean includeResult) { this.includeResult = includeResult; }
    public String getPrincipalSource() { return principalSource; }
    public void setPrincipalSource(String principalSource) { this.principalSource = principalSource; }
}
