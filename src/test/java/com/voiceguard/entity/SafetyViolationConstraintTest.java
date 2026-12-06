
package com.voiceguard.entity;

import com.voiceguard.enums.Severity;
import com.voiceguard.enums.ViolationType;
import com.voiceguard.repository.CallRecordRepository;
import com.voiceguard.repository.SafetyViolationRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
class SafetyViolationConstraintTest {

    @Autowired
    private CallRecordRepository callRecordRepository;

    @Autowired
    private SafetyViolationRepository safetyViolationRepository;

    @Test
    void preventsDuplicateViolationTypeForSameCall() {

        CallRecord call = new CallRecord();
        call.setCallId("CONSTRAINT-TEST-001");
        call.setAgentName("TestAgent");
        call.setCallTime(LocalDateTime.now());
        call.setTranscript("Test transcript");

        CallRecord savedCall = callRecordRepository.saveAndFlush(call);

        SafetyViolation first = new SafetyViolation();
        first.setCallRecord(savedCall);
        first.setViolationType(ViolationType.PII_EXPOSURE);
        first.setSeverity(Severity.CRITICAL);
        first.setDescription("First violation");
        first.setDetectedAt(LocalDateTime.now());

        safetyViolationRepository.saveAndFlush(first);

        SafetyViolation duplicate = new SafetyViolation();
        duplicate.setCallRecord(savedCall);
        duplicate.setViolationType(ViolationType.PII_EXPOSURE);
        duplicate.setSeverity(Severity.CRITICAL);
        duplicate.setDescription("Duplicate violation");
        duplicate.setDetectedAt(LocalDateTime.now());

        assertThrows(
                DataIntegrityViolationException.class,
                () -> safetyViolationRepository.saveAndFlush(duplicate)
        );
    }
}
