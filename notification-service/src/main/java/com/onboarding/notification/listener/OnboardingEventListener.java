package com.onboarding.notification.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onboarding.notification.model.Notification;
import com.onboarding.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OnboardingEventListener {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @Value("${hr.email:hr-admin@company.com}")
    private String hrEmail;

    @Value("${it.email:it-admin@company.com}")
    private String itEmail;

    @RabbitListener(queues = "notification-service-queue")
    public void handleEvent(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = objectMapper.readValue(message.getBody(), Map.class);
            log.info("[Consumer] Received event: {}", routingKey);
            dispatch(routingKey, data);
        } catch (Exception e) {
            // Log and ack — rethrowing causes infinite nack loops that kill the consumer
            log.error("[Consumer] Failed to process event {}: {}", routingKey, e.getMessage(), e);
        }
    }

    private void dispatch(String routingKey, Map<String, Object> data) {
        switch (routingKey) {
            case "employee.created"    -> handleEmployeeCreated(data);
            case "task.completed"      -> handleTaskCompleted(data);
            case "checklist.completed" -> handleChecklistCompleted(data);
            case "provisioning.success"-> handleProvisioningSuccess(data);
            case "provisioning.failed" -> handleProvisioningFailed(data);
            case "task.overdue"        -> handleTaskOverdue(data);
            default -> log.debug("[Consumer] No handler for routing key: {}", routingKey);
        }
    }

    private void handleEmployeeCreated(Map<String, Object> data) {
        String empId     = str(data, "employeeId");
        String name      = str(data, "name");
        String email     = str(data, "email");
        String mgEmail   = str(data, "managerEmail");
        String dept      = str(data, "department");
        String startDate = str(data, "startDate");

        // 1. Welcome email to joiner
        save(empId, email, "joiner", "employee.created", "email",
            "Welcome to SAP! Your onboarding has started",
            "Hi " + name + ", welcome aboard! Your onboarding checklist is ready.");

        // 2. IT notification
        save(empId, itEmail, "IT", "employee.created", "both",
            "New joiner needs tool access",
            "New joiner " + name + " (" + dept + ") starts on " + startDate + ". Tool provisioning triggered.");

        // 3. Manager (or HR if no manager)
        String managerRecipient = (mgEmail != null && !mgEmail.isBlank()) ? mgEmail : hrEmail;
        save(empId, managerRecipient, "manager", "employee.created", "email",
            "New joiner " + name + " starts on " + startDate,
            "Please set 30/60/90 day goals for " + name + ".");

        // 4. HR
        save(empId, hrEmail, "HR", "employee.created", "both",
            "Onboarding started for " + name,
            "Profile created for " + name + ". Checklist generated and tool provisioning triggered.");
    }

    private void handleTaskCompleted(Map<String, Object> data) {
        String empId = str(data, "employeeId");
        String title = str(data, "title");
        String owner = str(data, "owner");
        save(empId, hrEmail, "HR", "task.completed", "in-app",
            "Task completed: " + title,
            "Employee " + empId + " completed task \"" + title + "\" (owner: " + owner + ").");
    }

    private void handleChecklistCompleted(Map<String, Object> data) {
        String empId  = str(data, "employeeId");
        String email  = str(data, "email");
        String joinerEmail = (email != null && !email.isBlank()) ? email : "employee-" + empId + "@company.com";

        save(empId, hrEmail, "HR", "checklist.completed", "email",
            "Onboarding complete for employee " + empId,
            "All onboarding tasks have been completed.");

        save(empId, joinerEmail, "joiner", "checklist.completed", "email",
            "Congratulations! Onboarding complete",
            "You have completed all your onboarding tasks. Welcome to the team!");
    }

    private void handleProvisioningSuccess(Map<String, Object> data) {
        String empId   = str(data, "employeeId");
        String email   = str(data, "email");
        String tool    = str(data, "tool");
        boolean manual = Boolean.TRUE.equals(data.get("manual"));
        String recipient = (email != null && !email.isBlank()) ? email : "employee-" + empId + "@company.com";
        String toolMsg = manual ? tool : "tools have been";

        save(empId, recipient, "joiner", "provisioning.success", "both",
            "Your tool access is ready",
            "Your " + toolMsg + " provisioned successfully.");

        save(empId, itEmail, "IT", "provisioning.success", "in-app",
            "Tool access auto-provisioned successfully",
            "Tool provisioning for employee " + empId + " completed.");
    }

    private void handleProvisioningFailed(Map<String, Object> data) {
        String empId = str(data, "employeeId");
        String name  = str(data, "name");
        String label = (name != null && !name.isBlank()) ? name : empId;

        save(empId, itEmail, "IT", "provisioning.failed", "both",
            "URGENT: Manual provisioning needed for " + label,
            "LDAP/AD service is down. Tool provisioning for " + label +
            " has been QUEUED FOR MANUAL ACTION. Please provision tools manually.");

        save(empId, hrEmail, "HR", "provisioning.failed", "email",
            "Tool access failed for " + label,
            "LDAP/AD service is unreachable. IT Admin notified for manual provisioning.");
    }

    private void handleTaskOverdue(Map<String, Object> data) {
        String empId   = str(data, "employeeId");
        String email   = str(data, "email");
        String title   = str(data, "title");
        String dueDate = str(data, "dueDate");
        String recipient = (email != null && !email.isBlank()) ? email : "employee-" + empId + "@company.com";

        save(empId, recipient, "joiner", "task.overdue", "email",
            "Reminder: Task \"" + title + "\" is overdue",
            "Please complete \"" + title + "\" — it was due on " + dueDate + ".");
    }

    private void save(String empId, String recipient, String role, String event,
                      String channel, String subject, String message) {
        notificationService.saveAndDeliver(
            Notification.builder()
                .employeeId(empId)
                .recipient(recipient)
                .role(role)
                .event(event)
                .channel(channel)
                .subject(subject)
                .message(message)
                .build()
        );
    }

    private String str(Map<String, Object> data, String key) {
        Object v = data.get(key);
        return v != null ? v.toString() : null;
    }
}
