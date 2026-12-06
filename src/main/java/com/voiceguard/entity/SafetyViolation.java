
package com.voiceguard.entity;

import com.voiceguard.enums.Severity;
import com.voiceguard.enums.ViolationType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "safety_violations",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_call_violation_type",
            columnNames = {"call_record_id", "violation_type"}
        )
    }
)
public class SafetyViolation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "call_record_id", nullable = false)
    private CallRecord callRecord;

    @Enumerated(EnumType.STRING)
@Column(name = "violation_type", nullable = false)
private ViolationType violationType;

    @Enumerated(EnumType.STRING)
@Column(nullable = false)
private Severity severity;

    @Column(length = 1000)
    private String description;

    private LocalDateTime detectedAt;

    public SafetyViolation() {
    }

    public Long getId() {
        return id;
    }

    public CallRecord getCallRecord() {
        return callRecord;
    }

    public void setCallRecord(CallRecord callRecord) {
        this.callRecord = callRecord;
    }

    public ViolationType getViolationType() {
        return violationType;
    }

    public void setViolationType(ViolationType violationType) {
        this.violationType = violationType;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDetectedAt() {
        return detectedAt;
    }

    public void setDetectedAt(LocalDateTime detectedAt) {
        this.detectedAt = detectedAt;
    }
}
