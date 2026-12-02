package com.onboarding.provisioning.controller;

import com.onboarding.provisioning.service.ProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/provision")
@RequiredArgsConstructor
public class ProvisioningController {

    private final ProvisioningService provisioningService;

    // MUST be before /{employeeId} to prevent route shadowing
    @GetMapping("/circuit-breaker/status")
    public ResponseEntity<Map<String, Object>> circuitBreakerStatus() {
        return ResponseEntity.ok(provisioningService.getCircuitBreakerStats());
    }

    @PostMapping("/{employeeId}")
    public ResponseEntity<Map<String, Object>> provisionEmployee(
            @PathVariable String employeeId,
            @RequestBody Map<String, String> body) {
        Map<String, Object> result = provisioningService.provisionEmployee(
            employeeId,
            body.get("department"),
            body.get("name"),
            body.get("email")
        );
        return ResponseEntity.status(201).body(result);
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<Map<String, Object>> getProvisioningStatus(@PathVariable String employeeId) {
        return ResponseEntity.ok(provisioningService.getProvisioningStatus(employeeId));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllProvisions(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(provisioningService.getAllProvisions(status));
    }

    @PostMapping("/{employeeId}/retry")
    public ResponseEntity<List<Map<String, Object>>> retryFailed(
            @PathVariable String employeeId,
            @RequestBody(required = false) Map<String, String> body) {
        String name = body != null ? body.get("name") : null;
        String email = body != null ? body.get("email") : null;
        return ResponseEntity.ok(provisioningService.retryFailed(employeeId, name, email));
    }

    @DeleteMapping("/{employeeId}")
    public ResponseEntity<Map<String, Object>> revokeAll(@PathVariable String employeeId) {
        provisioningService.revokeAll(employeeId);
        return ResponseEntity.ok(Map.of(
            "message", "All tool access revoked",
            "employeeId", employeeId
        ));
    }

    @PatchMapping("/{employeeId}/manual-complete")
    public ResponseEntity<?> manualComplete(
            @PathVariable String employeeId,
            @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(
                provisioningService.manualComplete(employeeId, body.get("tool"), body.get("note"))
            );
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
}
