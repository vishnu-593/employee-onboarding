package com.onboarding.profile.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onboarding.profile.model.Employee;
import com.onboarding.profile.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    private final EmployeeRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${checklist.service.url}")
    private String checklistUrl;

    @Value("${provisioning.service.url}")
    private String provisioningUrl;

    private static final String EXCHANGE = "onboarding";

    public Employee createEmployee(Map<String, Object> body) {
        Employee employee = Employee.builder()
                .name((String) body.get("name"))
                .email((String) body.get("email"))
                .role((String) body.get("role"))
                .department((String) body.get("department"))
                .startDate(body.get("startDate") != null
                        ? java.time.LocalDate.parse((String) body.get("startDate")) : null)
                .managerId(body.get("managerId") != null
                        ? UUID.fromString((String) body.get("managerId")) : null)
                .build();

        employee = repository.save(employee);

        // Look up manager email
        String managerEmail = null;
        if (employee.getManagerId() != null) {
            managerEmail = repository.findById(employee.getManagerId())
                    .map(Employee::getEmail).orElse(null);
        }

        // Synchronous HTTP: generate checklist
        try {
            Map<String, Object> clBody = Map.of(
                    "employeeId", employee.getId().toString(),
                    "department", employee.getDepartment(),
                    "role", employee.getRole(),
                    "startDate", employee.getStartDate() != null ? employee.getStartDate().toString() : ""
            );
            restTemplate.postForObject(checklistUrl + "/checklist/generate", clBody, Map.class);
        } catch (Exception e) {
            log.warn("Checklist service unavailable: {}", e.getMessage());
        }

        // Synchronous HTTP: trigger provisioning
        try {
            Map<String, Object> pvBody = Map.of(
                    "department", employee.getDepartment(),
                    "role", employee.getRole(),
                    "email", employee.getEmail(),
                    "name", employee.getName()
            );
            restTemplate.postForObject(provisioningUrl + "/provision/" + employee.getId(), pvBody, Map.class);
        } catch (Exception e) {
            log.warn("Provisioning service unavailable: {}", e.getMessage());
        }

        // Async: publish event
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("employeeId", employee.getId().toString());
        event.put("name", employee.getName());
        event.put("email", employee.getEmail());
        event.put("managerEmail", managerEmail);
        event.put("department", employee.getDepartment());
        event.put("managerId", employee.getManagerId() != null ? employee.getManagerId().toString() : null);
        event.put("startDate", employee.getStartDate() != null ? employee.getStartDate().toString() : null);
        rabbitTemplate.convertAndSend(EXCHANGE, "employee.created", event);

        return employee;
    }

    public List<Employee> listEmployees(String email, String role, String department,
                                         String status, String manager) {
        if (email != null)      return repository.findByEmail(email).map(List::of).orElse(List.of());
        if (role != null)       return repository.findByRole(role);
        if (department != null) return repository.findByDepartment(department);
        if (status != null)     return repository.findByStatus(status);
        if (manager != null)    return repository.findByManagerId(UUID.fromString(manager));
        return repository.findAll();
    }

    public Optional<Employee> getEmployee(UUID id) {
        return repository.findById(id);
    }

    public Optional<Employee> updateEmployee(UUID id, Map<String, Object> body) {
        return repository.findById(id).map(emp -> {
            if (body.containsKey("name"))       emp.setName((String) body.get("name"));
            if (body.containsKey("email"))      emp.setEmail((String) body.get("email"));
            if (body.containsKey("role"))       emp.setRole((String) body.get("role"));
            if (body.containsKey("department")) emp.setDepartment((String) body.get("department"));
            if (body.containsKey("startDate") && body.get("startDate") != null)
                emp.setStartDate(java.time.LocalDate.parse((String) body.get("startDate")));
            if (body.containsKey("managerId")) {
                Object mid = body.get("managerId");
                emp.setManagerId(mid != null && !mid.toString().isBlank()
                        ? UUID.fromString(mid.toString()) : null);
            }
            return repository.save(emp);
        });
    }

    public Optional<Employee> updateStatus(UUID id, String status) {
        return repository.findById(id).map(emp -> {
            emp.setStatus(status);
            return repository.save(emp);
        });
    }

    public Optional<Employee> updatePersonal(UUID id, String phone, String emergencyContact) {
        return repository.findById(id).map(emp -> {
            if (phone != null)             emp.setPhone(phone);
            if (emergencyContact != null)  emp.setEmergencyContact(emergencyContact);
            return repository.save(emp);
        });
    }

    public Optional<Employee> addGoal(UUID id, Map<String, Object> goal) {
        return repository.findById(id).map(emp -> {
            try {
                List<Map<String, Object>> goals = objectMapper.readValue(
                        emp.getGoals(), new TypeReference<>() {});
                goals.add(goal);
                emp.setGoals(objectMapper.writeValueAsString(goals));
            } catch (Exception e) {
                log.error("Failed to parse goals JSON: {}", e.getMessage());
            }
            return repository.save(emp);
        });
    }

    public Optional<Employee> offboard(UUID id) {
        return repository.findById(id).map(emp -> {
            emp.setStatus("OFFBOARDED");
            Employee saved = repository.save(emp);
            Map<String, Object> event = Map.of("employeeId", id.toString());
            rabbitTemplate.convertAndSend(EXCHANGE, "employee.offboarded", event);
            return saved;
        });
    }
}
