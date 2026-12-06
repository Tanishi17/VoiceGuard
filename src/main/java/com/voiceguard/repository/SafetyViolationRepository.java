

package com.voiceguard.repository;

import com.voiceguard.entity.SafetyViolation;
import com.voiceguard.enums.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import com.voiceguard.enums.ViolationType;
import java.util.List;

public interface SafetyViolationRepository
        extends JpaRepository<SafetyViolation, Long> {

    List<SafetyViolation> findByCallRecordId(Long callId);

    long countBySeverity(Severity severity);

    boolean existsByCallRecordIdAndViolationType(
        Long callId,
        ViolationType violationType
);
}
