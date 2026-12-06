

package com.voiceguard.controller;

import com.voiceguard.entity.CallRecord;
import com.voiceguard.dto.SafetyViolationDTO;
import com.voiceguard.service.CallRecordService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/calls")
public class CallRecordController {

    private final CallRecordService service;

    public CallRecordController(CallRecordService service) {
        this.service = service;
    }

    @PostMapping
public CallRecord createCall(@Valid @RequestBody CallRecord callRecord) {
    return service.saveCall(callRecord);
}

    @GetMapping
    public List<CallRecord> getAllCalls() {
        return service.getAllCalls();
    }

    @GetMapping("/{id}")
    public CallRecord getCallById(@PathVariable Long id) {
        return service.getCallById(id);
    }

    @GetMapping("/{id}/violations")
    public List<SafetyViolationDTO> getViolations(@PathVariable Long id) {
        return service.getViolations(id);
    }
}
