package com.onboarding.minildap.controller;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@RestController
public class MiniLdapController {

    private static final Logger log = LoggerFactory.getLogger(MiniLdapController.class);

    private static final List<String> TOOLS =
        List.of("github", "btp", "jira", "vpn", "device", "sap-erp", "crm");

    private final AtomicReference<String> state = new AtomicReference<>("healthy");

    @Value("${mini.ldap.initial-state:healthy}")
    private String initialState;

    @PostConstruct
    public void init() {
        state.set(initialState);
        log.info("Mini LDAP Service started [state={}]", initialState);
    }

    // ── Admin endpoints ──────────────────────────────────────────────────────

    @PostMapping("/mini-ldap/admin/set-state")
    public ResponseEntity<?> setState(@RequestBody Map<String, String> body) {
        String newState = body.get("newState");
        if (!List.of("healthy", "slow", "down").contains(newState)) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "newState must be healthy | slow | down"));
        }
        String prev = state.getAndSet(newState);
        log.info("[MiniLDAP] State changed: {} → {}", prev, newState);
        return ResponseEntity.ok(Map.of("previous", prev, "current", newState));
    }

    @GetMapping("/mini-ldap/admin/state")
    public Map<String, String> getState() {
        return Map.of("state", state.get());
    }

    // ── Tool provisioning endpoints (one per tool) ───────────────────────────

    @PostMapping("/mini-ldap/{tool}")
    public ResponseEntity<?> provision(@PathVariable String tool,
                                       @RequestBody Map<String, Object> body)
        throws InterruptedException {

        if (!TOOLS.contains(tool)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Unknown tool: " + tool));
        }

        String employeeId = (String) body.get("employeeId");
        String name       = (String) body.getOrDefault("name", "user");
        String current    = state.get();

        log.info("[MiniLDAP] Provision {} for {} | state={}", tool, name, current);

        if ("down".equals(current)) {
            // Simulate full outage — hang until client timeout fires circuit breaker
            Thread.sleep(10_000);
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "LDAP service unavailable"));
        }

        if ("slow".equals(current)) {
            // 4s > 3s timeout set in provisioning-service → triggers failure
            Thread.sleep(4_000);
        }

        String account = name.toLowerCase().replaceAll("\\s+", ".") + "@corporate.ldap";
        return ResponseEntity.ok(Map.of(
            "tool",          tool,
            "employeeId",    employeeId,
            "status",        "PROVISIONED",
            "account",       account,
            "provisionedAt", Instant.now().toString()
        ));
    }

    // ── Health ────────────────────────────────────────────────────────────────

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status",  "UP",
            "service", "mini-ldap-service",
            "state",   state.get()
        );
    }
}
