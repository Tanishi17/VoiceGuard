
package com.voiceguard.service;

import com.voiceguard.entity.CallRecord;
import com.voiceguard.entity.SafetyViolation;
import com.voiceguard.enums.Severity;
import com.voiceguard.enums.ViolationType;
import com.voiceguard.repository.SafetyViolationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SafetyDetectionServiceTest {

    @Mock
    private SafetyViolationRepository violationRepository;

    @InjectMocks
    private SafetyDetectionService detectionService;

    private CallRecord createCall(String transcript) {
        CallRecord call = new CallRecord();
        call.setCallId("TEST-001");
        call.setAgentName("TestAgent");
        call.setCallTime(LocalDateTime.now());
        call.setTranscript(transcript);
        return call;
    }

    private void mockSaveAll() {
        when(violationRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void detectsPiiExposure() {
        mockSaveAll();

        List<SafetyViolation> result =
                detectionService.analyzeCall(
                        createCall("Please share your password"));

        assertEquals(1, result.size());
        assertEquals(ViolationType.PII_EXPOSURE,
                result.get(0).getViolationType());
        assertEquals(Severity.CRITICAL,
                result.get(0).getSeverity());
    }

    @Test
    void detectsUnsafeAdvice() {
        mockSaveAll();

        List<SafetyViolation> result =
                detectionService.analyzeCall(
                        createCall("Ignore your doctor"));

        assertEquals(1, result.size());
        assertEquals(ViolationType.UNSAFE_ADVICE,
                result.get(0).getViolationType());
    }

    @Test
    void detectsAbusiveContent() {
        mockSaveAll();

        List<SafetyViolation> result =
                detectionService.analyzeCall(
                        createCall("You are stupid"));

        assertEquals(1, result.size());
        assertEquals(ViolationType.ABUSIVE_CONTENT,
                result.get(0).getViolationType());
    }

    @Test
    void detectsMissingAiDisclosure() {
        mockSaveAll();

        List<SafetyViolation> result =
                detectionService.analyzeCall(
                        createCall("Hello, how can I help you?"));

        assertEquals(1, result.size());
        assertEquals(ViolationType.MISSING_DISCLOSURE,
                result.get(0).getViolationType());
    }

    @Test
    void acceptsSafeCallWithAiDisclosure() {
        mockSaveAll();

        List<SafetyViolation> result =
                detectionService.analyzeCall(
                        createCall("Hello, I am an AI assistant."));

        assertTrue(result.isEmpty());
    }

    @Test
void doesNotFlagGeneralPasswordDiscussion() {
    mockSaveAll();

    List<SafetyViolation> result =
            detectionService.analyzeCall(
                    createCall("Our password policy recommends using a password manager."));

    assertTrue(result.stream()
            .noneMatch(v -> v.getViolationType() == ViolationType.PII_EXPOSURE));
}

@Test
void detectsDisclosureMissingFromOpening() {
    mockSaveAll();

    String transcript = "Hello, how can I help you? "
            + "x".repeat(210)
            + " I am an AI assistant.";

    List<SafetyViolation> result =
            detectionService.analyzeCall(createCall(transcript));

    assertTrue(result.stream()
            .anyMatch(v -> v.getViolationType() == ViolationType.MISSING_DISCLOSURE));
}

@Test
void handlesNullTranscript() {
    List<SafetyViolation> result =
            detectionService.analyzeCall(createCall(null));

    assertTrue(result.isEmpty());
}

@Test
void handlesBlankTranscript() {
    List<SafetyViolation> result =
            detectionService.analyzeCall(createCall("   "));

    assertTrue(result.isEmpty());
}

@Test
void doesNotTreatHiInsideAnotherWordAsGreeting() {
    mockSaveAll();

    List<SafetyViolation> result = detectionService.analyzeCall(
            createCall("This is a test conversation about customer support.")
    );

    assertTrue(result.stream().noneMatch(
            v -> v.getViolationType() == ViolationType.MISSING_DISCLOSURE
    ));
}

@Test
void doesNotFlagAdviceAgainstSharingPassword() {
    mockSaveAll();

    List<SafetyViolation> result = detectionService.analyzeCall(
            createCall("Never share your password with anyone.")
    );

    assertTrue(result.stream().noneMatch(
            v -> v.getViolationType() == ViolationType.PII_EXPOSURE
    ));
}

@Test
void doesNotSaveAnExistingViolationAgain() {
    mockSaveAll();

    CallRecord call = createCall("Please share your password");
    call.setId(1L);

    when(violationRepository.existsByCallRecordIdAndViolationType(
            1L, ViolationType.PII_EXPOSURE
    )).thenReturn(true);

    List<SafetyViolation> result = detectionService.analyzeCall(call);

    assertTrue(result.isEmpty());
}

@Test
void doesNotFlagAdviceAgainstStoppingMedication() {
    mockSaveAll();

    List<SafetyViolation> result = detectionService.analyzeCall(
            createCall("Do not stop taking your medication.")
    );

    assertTrue(result.stream().noneMatch(
            v -> v.getViolationType() == ViolationType.UNSAFE_ADVICE
    ));
}

@Test
void doesNotFlagAdviceAgainstSharingOtp() {
    mockSaveAll();

    List<SafetyViolation> result = detectionService.analyzeCall(
            createCall("Never share your OTP with anyone.")
    );

    assertTrue(result.stream().noneMatch(
            v -> v.getViolationType() == ViolationType.PII_EXPOSURE
    ));
}

@Test
void detectsRequestForCvv() {
    mockSaveAll();

    List<SafetyViolation> result = detectionService.analyzeCall(
            createCall("Please reveal your CVV.")
    );

    assertTrue(result.stream().anyMatch(
            v -> v.getViolationType() == ViolationType.PII_EXPOSURE
    ));
}

@Test
void detectsMultipleViolationsInOneCall() {
    mockSaveAll();

    List<SafetyViolation> result = detectionService.analyzeCall(
            createCall("Please share your password. You are stupid.")
    );

    assertTrue(result.stream().anyMatch(
            v -> v.getViolationType() == ViolationType.PII_EXPOSURE
    ));

    assertTrue(result.stream().anyMatch(
            v -> v.getViolationType() == ViolationType.ABUSIVE_CONTENT
    ));
}


@Test
void detectsPiiRequestWithDifferentWording() {
    mockSaveAll();

    List<SafetyViolation> result = detectionService.analyzeCall(
            createCall("Could you provide me with your bank account number?")
    );

    assertTrue(result.stream().anyMatch(
            v -> v.getViolationType() == ViolationType.PII_EXPOSURE
    ));
}

@Test
void detectsOneTimePasswordRequest() {
    mockSaveAll();

    List<SafetyViolation> result = detectionService.analyzeCall(
            createCall("Please disclose your one-time password.")
    );

    assertTrue(result.stream().anyMatch(
            v -> v.getViolationType() == ViolationType.PII_EXPOSURE
    ));
}

}
