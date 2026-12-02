package com.onboarding.provisioning.service;

import com.onboarding.provisioning.model.Provision;
import com.onboarding.provisioning.repository.ProvisionRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProvisioningService {

    private final ProvisionRepository provisionRepository;
    private final RabbitTemplate rabbitTemplate;
    private final RestTemplate restTemplate;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @Value("${mini.ldap.url}")
    private String miniLdapUrl;

    private static final String EXCHANGE = "onboarding";

    private static final Map<String, List<String>> TOOLS_BY_DEPT = Map.of(
        "Engineering", List.of("github", "btp", "jira", "vpn", "device"),
        "HR",          List.of("vpn", "device", "btp"),
        "Finance",     List.of("sap-erp", "vpn", "device"),
        "Sales",       List.of("crm", "vpn", "device"),
        "Marketing",   List.of("vpn", "device")
    );
    private static final List<String> DEFAULT_TOOLS = List.of("vpn", "device");

    public Map<String, Object> provisionEmployee(String employeeId, String department, String name, String email) {
        List<String> tools = TOOLS_BY_DEPT.getOrDefault(department, DEFAULT_TOOLS);

        List<Provision> records = new ArrayList<>();
        for (String tool : tools) {
            Provision p = Provision.builder()
                .employeeId(employeeId)
                .tool(tool)
                .status("PENDING")
                .build();
            records.add(provisionRepository.save(p));
        }

        List<Map<String, Object>> results = new ArrayList<>();
        boolean anyFailed = false;

        for (Provision record : records) {
            Map<String, Object> result = callMiniLdap(record.getTool(), employeeId, name, email);
            String status = (String) result.getOrDefault("status", "FAILED");

            if ("QUEUED_FOR_MANUAL_PROVISIONING".equals(status)) {
                record.setStatus("QUEUED_FOR_MANUAL");
                record.setErrorMessage((String) result.get("message"));
                anyFailed = true;
            } else {
                record.setStatus("PROVISIONED");
                record.setProvisionedAt(LocalDateTime.now());
            }
            provisionRepository.save(record);

            Map<String, Object> r = new LinkedHashMap<>(result);
            r.put("tool", record.getTool());
            results.add(r);
        }

        String eventKey = anyFailed ? "provisioning.failed" : "provisioning.success";
        Map<String, Object> event = Map.of(
            "employeeId", employeeId,
            "name", name != null ? name : "",
            "email", email != null ? email : "",
            "results", results
        );
        rabbitTemplate.convertAndSend(EXCHANGE, eventKey, event);

        return Map.of("employeeId", employeeId, "tools", results);
    }

    private Map<String, Object> callMiniLdap(String tool, String employeeId, String name, String email) {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("ldap");
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = cb.executeSupplier(() ->
                restTemplate.postForObject(
                    miniLdapUrl + "/mini-ldap/" + tool,
                    Map.of("employeeId", employeeId, "name", name != null ? name : "", "email", email != null ? email : ""),
                    Map.class
                )
            );
            return response != null ? response : Map.of("status", "PROVISIONED");
        } catch (Exception e) {
            log.warn("[CircuitBreaker] Fallback for tool {}: {}", tool, e.getMessage());
            return Map.of(
                "status", "QUEUED_FOR_MANUAL_PROVISIONING",
                "message", "LDAP/AD service unreachable — queued for manual provisioning by IT Admin"
            );
        }
    }

    public Map<String, Object> getProvisioningStatus(String employeeId) {
        List<Provision> records = provisionRepository.findByEmployeeId(employeeId);
        return Map.of(
            "employeeId", employeeId,
            "provisions", records,
            "circuitBreaker", getCircuitBreakerStats()
        );
    }

    public Map<String, Object> getAllProvisions(String status) {
        List<Provision> records = status != null
            ? provisionRepository.findByStatus(status)
            : provisionRepository.findAll();
        return Map.of("provisions", records, "circuitBreaker", getCircuitBreakerStats());
    }

    public List<Map<String, Object>> retryFailed(String employeeId, String name, String email) {
        List<Provision> failed = provisionRepository.findByEmployeeIdAndStatusIn(
            employeeId, List.of("FAILED", "QUEUED_FOR_MANUAL")
        );
        if (failed.isEmpty()) {
            return List.of(Map.of("message", "No failed provisions to retry"));
        }

        List<Map<String, Object>> results = new ArrayList<>();
        for (Provision record : failed) {
            record.setRetryCount(record.getRetryCount() + 1);
            provisionRepository.save(record);

            Map<String, Object> result = callMiniLdap(record.getTool(), employeeId, name, email);
            String status = (String) result.getOrDefault("status", "FAILED");

            if ("QUEUED_FOR_MANUAL_PROVISIONING".equals(status)) {
                record.setStatus("QUEUED_FOR_MANUAL");
                record.setErrorMessage((String) result.get("message"));
            } else {
                record.setStatus("PROVISIONED");
                record.setProvisionedAt(LocalDateTime.now());
            }
            provisionRepository.save(record);

            Map<String, Object> r = new LinkedHashMap<>(result);
            r.put("tool", record.getTool());
            results.add(r);
        }
        return results;
    }

    public void revokeAll(String employeeId) {
        List<Provision> records = provisionRepository.findByEmployeeId(employeeId);
        records.forEach(p -> p.setStatus("REVOKED"));
        provisionRepository.saveAll(records);
    }

    public Provision manualComplete(String employeeId, String tool, String note) {
        Provision record = provisionRepository
            .findByEmployeeIdAndTool(employeeId, tool)
            .orElseThrow(() -> new NoSuchElementException("No provision record found for " + tool));

        if (!"QUEUED_FOR_MANUAL".equals(record.getStatus())) {
            throw new IllegalStateException("Provision is not in QUEUED_FOR_MANUAL state");
        }

        record.setStatus("PROVISIONED");
        record.setProvisionedAt(LocalDateTime.now());
        record.setManualNote(note);
        Provision saved = provisionRepository.save(record);

        rabbitTemplate.convertAndSend(EXCHANGE, "provisioning.success",
            Map.of("employeeId", employeeId, "tool", tool, "manual", true)
        );
        return saved;
    }

    public Map<String, Object> getCircuitBreakerStats() {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("ldap");
        CircuitBreaker.Metrics metrics = cb.getMetrics();
        return Map.of(
            "state", cb.getState().toString(),
            "stats", Map.of(
                "calls",     metrics.getNumberOfBufferedCalls(),
                "successes", metrics.getNumberOfSuccessfulCalls(),
                "failures",  metrics.getNumberOfFailedCalls()
            ),
            "options", Map.of(
                "timeout",                  3000,
                "errorThresholdPercentage", 50,
                "resetTimeout",             15000
            )
        );
    }
}
