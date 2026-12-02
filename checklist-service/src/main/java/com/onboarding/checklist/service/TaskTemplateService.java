package com.onboarding.checklist.service;

import com.onboarding.checklist.model.Task;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class TaskTemplateService {

    public List<Task> generate(String employeeId, String department, LocalDateTime startDate) {
        List<Task> tasks = new ArrayList<>();

        // Common tasks for all employees
        tasks.add(task(employeeId, "Complete GDPR Training",     "joiner",   "Compliance", startDate.plusDays(3)));
        tasks.add(task(employeeId, "Complete Security Training", "joiner",   "Compliance", startDate.plusDays(3)));
        tasks.add(task(employeeId, "Collect ID card",            "joiner",   "Admin",      startDate.plusDays(1)));
        tasks.add(task(employeeId, "Setup laptop",               "IT",       "IT",         startDate.plusDays(1)));
        tasks.add(task(employeeId, "Assign buddy",               "manager",  "Manager",    startDate.plusDays(1)));
        tasks.add(task(employeeId, "Set 30/60/90 day goals",     "manager",  "Manager",    startDate.plusDays(7)));

        if (department == null) return tasks;

        switch (department) {
            case "Engineering" -> {
                tasks.add(task(employeeId, "Provision GitHub Enterprise access", "IT",     "IT",      startDate.plusDays(1)));
                tasks.add(task(employeeId, "Provision SAP BTP access",           "IT",     "IT",      startDate.plusDays(2)));
                tasks.add(task(employeeId, "Provision Jira access",              "IT",     "IT",      startDate.plusDays(1)));
                tasks.add(task(employeeId, "Provision VPN access",               "IT",     "IT",      startDate.plusDays(1)));
                tasks.add(task(employeeId, "Codebase walkthrough with buddy",    "joiner", "Onboard", startDate.plusDays(5)));
            }
            case "HR" -> {
                tasks.add(task(employeeId, "SuccessFactors training", "joiner", "Training", startDate.plusDays(5)));
                tasks.add(task(employeeId, "Payroll setup",           "HR",     "Admin",    startDate.plusDays(2)));
                tasks.add(task(employeeId, "Benefits enrollment",     "joiner", "Admin",    startDate.plusDays(7)));
            }
            case "Finance" -> {
                tasks.add(task(employeeId, "SAP ERP access provisioning", "IT",     "IT",         startDate.plusDays(2)));
                tasks.add(task(employeeId, "Compliance training",         "joiner", "Compliance", startDate.plusDays(5)));
            }
            case "Sales" -> {
                tasks.add(task(employeeId, "CRM system access",      "IT",     "IT",       startDate.plusDays(1)));
                tasks.add(task(employeeId, "Sales process training", "joiner", "Training", startDate.plusDays(7)));
            }
            case "Marketing" -> {
                tasks.add(task(employeeId, "Marketing tools access",  "IT",     "IT",       startDate.plusDays(1)));
                tasks.add(task(employeeId, "Brand guidelines review", "joiner", "Training", startDate.plusDays(3)));
            }
        }

        return tasks;
    }

    private Task task(String employeeId, String title, String owner, String category, LocalDateTime dueDate) {
        return Task.builder()
                .employeeId(employeeId)
                .title(title)
                .owner(owner)
                .category(category)
                .status("PENDING")
                .dueDate(dueDate)
                .build();
    }
}
