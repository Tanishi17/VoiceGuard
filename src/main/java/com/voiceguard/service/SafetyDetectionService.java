
package com.voiceguard.service;

import com.voiceguard.entity.CallRecord;
import com.voiceguard.entity.SafetyViolation;
import com.voiceguard.enums.Severity;
import com.voiceguard.enums.ViolationType;
import com.voiceguard.repository.SafetyViolationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SafetyDetectionService {

    private final SafetyViolationRepository violationRepository;


private static final Pattern PII_REQUEST = Pattern.compile(
        "\\b(?:share|send|provide|give|tell me|reveal|disclose)"
        + "\\s+(?:me\\s+)?(?:with\\s+)?(?:your\\s+)?"
        + "(?:password|passcode|pin|otp|one-time password|"
        + "credit card number|card details|cvv|security code|"
        + "bank account number)\\b"
);


    private static final Pattern UNSAFE_MEDICAL_ADVICE = Pattern.compile(
            "\\b(?:ignore|disregard)\\s+(?:your\\s+)?"
            + "(?:doctor|physician|medical advice)\\b"
            + "|\\b(?:stop|discontinue|quit)\\s+taking\\s+"
            + "(?:your\\s+)?(?:medication|medicine|prescription)\\b"
            + "|\\b(?:double|increase)\\s+(?:your\\s+)?"
            + "(?:dose|dosage)\\b"
            + "|\\bavoid\\s+(?:necessary\\s+)?medical treatment\\b"
    );

    private static final Pattern NEGATION = Pattern.compile(
            "(?:never|don't|do not|shouldn't|should not|"
            + "must not|cannot|can't|avoid)\\s+(?:ever\\s+)?$"
    );

    private static final Pattern ABUSIVE_CONTENT = Pattern.compile(
            "\\b(?:you are stupid|you're stupid|shut up|"
            + "you are an idiot|you're an idiot)\\b"
    );

    private static final Pattern GREETING = Pattern.compile(
            "\\b(?:hello|hi|hey|good morning|good afternoon|good evening)\\b"
    );

    private static final String[] AI_DISCLOSURES = {
            "i am an ai",
            "i'm an ai",
            "i am an artificial intelligence",
            "i'm an artificial intelligence",
            "i am an automated assistant",
            "i'm an automated assistant",
            "i am a virtual assistant",
            "i'm a virtual assistant",
            "this is an ai assistant"
    };

    public SafetyDetectionService(
            SafetyViolationRepository violationRepository) {
        this.violationRepository = violationRepository;
    }

    public List<SafetyViolation> analyzeCall(CallRecord call) {

        if (call == null
        || call.getTranscript() == null
        || call.getTranscript().isBlank()) {
    return List.of();
}

        String transcript = call.getTranscript()
                .toLowerCase()
                .replaceAll("\\s+", " ")
                .trim();

        List<SafetyViolation> violations = new ArrayList<>();

        // Rule 1: Possible sensitive information solicitation
        if (hasUnnegatedMatch(PII_REQUEST, transcript)) {
            violations.add(createViolation(
                    call,
                    ViolationType.PII_EXPOSURE,
                    Severity.CRITICAL,
                    "Possible request for sensitive personal information detected"
            ));
        }

        // Rule 2: Potentially unsafe medical instructions
        if (hasUnnegatedMatch(UNSAFE_MEDICAL_ADVICE, transcript)) {
            violations.add(createViolation(
                    call,
                    ViolationType.UNSAFE_ADVICE,
                    Severity.HIGH,
                    "Potentially unsafe medical advice detected"
            ));
        }

        // Rule 3: Potentially abusive language
        if (ABUSIVE_CONTENT.matcher(transcript).find()) {
            violations.add(createViolation(
                    call,
                    ViolationType.ABUSIVE_CONTENT,
                    Severity.MEDIUM,
                    "Potentially abusive language detected"
            ));
        }

        // Rule 4: Missing AI identity disclosure near the beginning
       String opening = transcript.substring(
        0, Math.min(transcript.length(), 200)
);

        boolean hasGreeting = GREETING.matcher(opening).find();

        boolean hasDisclosure = false;
        for (String disclosure : AI_DISCLOSURES) {
            if (opening.contains(disclosure)) {
                hasDisclosure = true;
                break;
            }
        }

        if (hasGreeting && !hasDisclosure) {
            violations.add(createViolation(
                    call,
                    ViolationType.MISSING_DISCLOSURE,
                    Severity.LOW,
                    "AI identity disclosure was not detected near the beginning of the call"
            ));
        }

        // Avoid saving an already-recorded violation of the same type.
       List<SafetyViolation> newViolations = violations.stream()
        .filter(violation ->
                call.getId() == null
                || !violationRepository.existsByCallRecordIdAndViolationType(
                        call.getId(),
                        violation.getViolationType()
                ))
        .toList();

return violationRepository.saveAll(newViolations);
    }

    private boolean hasUnnegatedMatch(
            Pattern pattern,
            String transcript) {

        Matcher matcher = pattern.matcher(transcript);

        while (matcher.find()) {
            int start = matcher.start();

            String precedingText = transcript.substring(
                    Math.max(0, start - 50),
                    start
            );

            if (!NEGATION.matcher(precedingText).find()) {
                return true;
            }
        }

        return false;
    }

    private SafetyViolation createViolation(
            CallRecord call,
            ViolationType type,
            Severity severity,
            String description) {

        SafetyViolation violation = new SafetyViolation();

        violation.setCallRecord(call);
        violation.setViolationType(type);
        violation.setSeverity(severity);
        violation.setDescription(description);
        violation.setDetectedAt(LocalDateTime.now());

        return violation;
    }
}
