
package com.voiceguard.service;

import com.voiceguard.entity.CallRecord;
import com.voiceguard.entity.SafetyViolation;
import com.voiceguard.dto.SafetyViolationDTO;
import com.voiceguard.repository.CallRecordRepository;
import com.voiceguard.repository.SafetyViolationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

@Service
public class CallRecordService {

    private final CallRecordRepository repository;
    private final SafetyDetectionService detectionService;
    private final SafetyViolationRepository violationRepository;

    public CallRecordService(
            CallRecordRepository repository,
            SafetyDetectionService detectionService,
            SafetyViolationRepository violationRepository) {
        this.repository = repository;
        this.detectionService = detectionService;
        this.violationRepository = violationRepository;
    }

    @Transactional
    public CallRecord saveCall(CallRecord callRecord) {
        CallRecord savedCall = repository.save(callRecord);
        detectionService.analyzeCall(savedCall);
        return savedCall;
    }

    public List<CallRecord> getAllCalls() {
        return repository.findAll();
    }

    public CallRecord getCallById(Long id) {
    return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Call record not found"
            ));
}

    public List<SafetyViolationDTO> getViolations(Long callId) {

        List<SafetyViolation> violations =
                violationRepository.findByCallRecordId(callId);

        return violations.stream()
                .map(violation -> new SafetyViolationDTO(
                        violation.getId(),
                        violation.getCallRecord().getCallId(),
                        violation.getViolationType().name(),
                        violation.getSeverity().name(),
                        violation.getDescription(),
                        violation.getDetectedAt()
                ))
                .toList();
    }
}
