package com.onboarding.checklist.controller;

import com.onboarding.checklist.model.Task;
import com.onboarding.checklist.service.ChecklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/checklist")
@RequiredArgsConstructor
public class ChecklistController {

    private final ChecklistService checklistService;

    // ── Static routes first (must precede /{employeeId} to avoid shadowing) ──

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@RequestBody Map<String, String> body) {
        String employeeId  = body.get("employeeId");
        String department  = body.get("department");
        String startDate   = body.get("startDate");
        if (employeeId == null || department == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "employeeId and department are required"));
        }
        var tasks = checklistService.generate(employeeId, department, startDate);
        return ResponseEntity.status(201).body(Map.of("employeeId", employeeId, "tasksCreated", tasks.size()));
    }

    @GetMapping("/overdue")
    public ResponseEntity<?> overdue(@RequestParam(required = false) String role) {
        if (!"HR".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "Only HR can view overdue tasks. Pass ?role=HR"));
        }
        return ResponseEntity.ok(checklistService.getOverdue());
    }

    @GetMapping("/template")
    public ResponseEntity<?> template(@RequestParam(required = false) String department) {
        return ResponseEntity.ok(checklistService.generateTemplate(department != null ? department : "Engineering"));
    }

    @GetMapping("/tasks")
    public ResponseEntity<?> tasks(
            @RequestParam(required = false) String owner,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(checklistService.getByOwnerAndStatus(owner, status));
    }

    @GetMapping("/progress")
    public ResponseEntity<?> progress(@RequestParam(required = false) String role) {
        if (role == null || (!role.equals("HR") && !role.equals("manager"))) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Only HR or managers can view progress. Pass ?role=HR or ?role=manager"));
        }
        return ResponseEntity.ok(checklistService.getProgress());
    }

    // ── Parameterised routes ──────────────────────────────────────────────────

    @GetMapping("/{employeeId}")
    public ResponseEntity<?> getChecklist(
            @PathVariable String employeeId,
            @RequestParam(required = false) String owner,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(checklistService.getChecklist(employeeId, owner, status));
    }

    @PostMapping("/{employeeId}/tasks")
    public ResponseEntity<?> addTask(@PathVariable String employeeId, @RequestBody Task task) {
        return ResponseEntity.status(201).body(checklistService.addTask(employeeId, task));
    }

    @PatchMapping("/{employeeId}/tasks/{taskId}/complete")
    public ResponseEntity<?> completeTask(@PathVariable String employeeId, @PathVariable String taskId) {
        try {
            return ResponseEntity.ok(checklistService.completeTask(employeeId, taskId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{employeeId}/tasks/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable String employeeId, @PathVariable String taskId) {
        try {
            checklistService.deleteTask(employeeId, taskId);
            return ResponseEntity.ok(Map.of("message", "Task removed", "id", taskId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
}
