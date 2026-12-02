package com.onboarding.profile.controller;

import com.onboarding.profile.model.Employee;
import com.onboarding.profile.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService service;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        List<String> required = List.of("name", "email", "role", "department", "startDate");
        for (String field : required) {
            if (body.get(field) == null || body.get(field).toString().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", field + " is required"));
            }
        }
        try {
            Employee emp = service.createEmployee(body);
            return ResponseEntity.status(HttpStatus.CREATED).body(emp);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Employee with this email already exists"));
        }
    }

    @GetMapping
    public ResponseEntity<List<Employee>> list(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String manager) {
        return ResponseEntity.ok(service.listEmployees(email, role, department, status, manager));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id) {
        return service.getEmployee(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Employee not found")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        return service.updateEmployee(id, body)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Employee not found")));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        List<String> allowed = List.of("PENDING", "ACTIVE", "COMPLETED", "OFFBOARDED");
        if (!allowed.contains(status)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "status must be one of: " + String.join(", ", allowed)));
        }
        return service.updateStatus(id, status)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Employee not found")));
    }

    @PatchMapping("/{id}/personal")
    public ResponseEntity<?> updatePersonal(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        return service.updatePersonal(id, body.get("phone"), body.get("emergencyContact"))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Employee not found")));
    }

    @PostMapping("/{id}/goals")
    public ResponseEntity<?> addGoal(@PathVariable UUID id,
                                     @RequestParam(required = false) String role,
                                     @RequestBody Map<String, Object> goal) {
        if (!"manager".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only managers can set goals. Pass ?role=manager"));
        }
        return service.addGoal(id, goal)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Employee not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> offboard(@PathVariable UUID id) {
        return service.offboard(id)
                .<ResponseEntity<?>>map(e -> ResponseEntity.ok(
                        Map.of("message", "Employee offboarded", "id", id.toString())))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Employee not found")));
    }
}
