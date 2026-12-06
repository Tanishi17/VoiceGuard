
package com.voiceguard.dto;

public class DashboardDTO {

    private long totalCalls;
    private long totalViolations;
    private long criticalViolations;
    private double complianceScore;

    public DashboardDTO(long totalCalls, long totalViolations,
                        long criticalViolations, double complianceScore) {
        this.totalCalls = totalCalls;
        this.totalViolations = totalViolations;
        this.criticalViolations = criticalViolations;
        this.complianceScore = complianceScore;
    }

    public long getTotalCalls() {
        return totalCalls;
    }

    public long getTotalViolations() {
        return totalViolations;
    }

    public long getCriticalViolations() {
        return criticalViolations;
    }

    public double getComplianceScore() {
        return complianceScore;
    }
}
