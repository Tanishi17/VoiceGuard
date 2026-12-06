
package com.voiceguard.service;

import com.voiceguard.dto.DashboardDTO;
import com.voiceguard.enums.Severity;
import com.voiceguard.repository.CallRecordRepository;
import com.voiceguard.repository.SafetyViolationRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final CallRecordRepository callRepository;
    private final SafetyViolationRepository violationRepository;

    public DashboardService(
            CallRecordRepository callRepository,
            SafetyViolationRepository violationRepository) {
        this.callRepository = callRepository;
        this.violationRepository = violationRepository;
    }

    public DashboardDTO getDashboardSummary() {

        long totalCalls = callRepository.count();

        long totalViolations = violationRepository.count();

        long criticalViolations =
                violationRepository.countBySeverity(Severity.CRITICAL);

        long low = violationRepository.countBySeverity(Severity.LOW);
        long medium = violationRepository.countBySeverity(Severity.MEDIUM);
        long high = violationRepository.countBySeverity(Severity.HIGH);
        long critical = criticalViolations;

        double penalty = (low * 2) + (medium * 5)
                + (high * 15) + (critical * 25);

        double complianceScore = Math.max(0, 100 - penalty);

        return new DashboardDTO(
                totalCalls,
                totalViolations,
                criticalViolations,
                complianceScore
        );
    }
}
