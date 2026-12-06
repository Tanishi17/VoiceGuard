
package com.voiceguard.dto;

import java.time.LocalDateTime;

public class SafetyViolationDTO {

    private Long id;
    private String callId;
    private String violationType;
    private String severity;
    private String description;
    private LocalDateTime detectedAt;

    public SafetyViolationDTO(
            Long id,
            String callId,
            String violationType,
            String severity,
            String description,
            LocalDateTime detectedAt) {

        this.id = id;
        this.callId = callId;
        this.violationType = violationType;
        this.severity = severity;
        this.description = description;
        this.detectedAt = detectedAt;
    }

    public Long getId() { return id; }
    public String getCallId() { return callId; }
    public String getViolationType() { return violationType; }
    public String getSeverity() { return severity; }
    public String getDescription() { return description; }
    public LocalDateTime getDetectedAt() { return detectedAt; }
}
