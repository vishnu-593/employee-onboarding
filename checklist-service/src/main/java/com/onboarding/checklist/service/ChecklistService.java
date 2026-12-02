package com.onboarding.checklist.service;

import com.onboarding.checklist.model.Task;
import com.onboarding.checklist.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChecklistService {

    private static final String EXCHANGE = "onboarding";

    private final TaskRepository taskRepository;
    private final TaskTemplateService templateService;
    private final RabbitTemplate rabbitTemplate;
    private final MongoTemplate mongoTemplate;

    public List<Task> generate(String employeeId, String department, String startDateStr) {
        LocalDateTime start = (startDateStr != null && !startDateStr.isBlank())
                ? LocalDateTime.parse(startDateStr + "T00:00:00")
                : LocalDateTime.now();

        List<Task> tasks = templateService.generate(employeeId, department, start);
        return taskRepository.saveAll(tasks);
    }

    public List<Task> getChecklist(String employeeId, String owner, String status) {
        if (owner != null && status != null) {
            return taskRepository.findByEmployeeId(employeeId).stream()
                    .filter(t -> owner.equals(t.getOwner()) && status.equals(t.getStatus()))
                    .toList();
        }
        if (owner != null) {
            return taskRepository.findByEmployeeId(employeeId).stream()
                    .filter(t -> owner.equals(t.getOwner()))
                    .toList();
        }
        if (status != null) {
            return taskRepository.findByEmployeeIdAndStatus(employeeId, status);
        }
        return taskRepository.findByEmployeeId(employeeId);
    }

    public List<Task> getOverdue() {
        return taskRepository.findByStatusAndDueDateBefore("PENDING", LocalDateTime.now());
    }

    public List<Task> getByOwnerAndStatus(String owner, String status) {
        if (owner != null && status != null) return taskRepository.findByOwnerAndStatus(owner, status);
        if (owner != null)  return taskRepository.findByOwner(owner);
        if (status != null) return taskRepository.findByStatus(status);
        return taskRepository.findAll();
    }

    public List<Map<String, Object>> getProgress() {
        Aggregation totalAgg = Aggregation.newAggregation(
                Aggregation.group("employeeId").count().as("total")
        );
        Aggregation completedAgg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("status").is("COMPLETED")),
                Aggregation.group("employeeId").count().as("completed")
        );

        List<Document> totals = mongoTemplate
                .aggregate(totalAgg, "tasks", Document.class).getMappedResults();
        List<Document> completedDocs = mongoTemplate
                .aggregate(completedAgg, "tasks", Document.class).getMappedResults();

        Map<String, Integer> completedMap = new HashMap<>();
        for (Document doc : completedDocs) {
            completedMap.put(doc.getString("_id"), doc.getInteger("completed"));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Document doc : totals) {
            String empId = doc.getString("_id");
            int total    = doc.getInteger("total");
            int comp     = completedMap.getOrDefault(empId, 0);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("employeeId", empId);
            row.put("total",      total);
            row.put("completed",  comp);
            row.put("percent",    total > 0 ? Math.round((comp * 100.0) / total) : 0);
            result.add(row);
        }
        return result;
    }

    public Task addTask(String employeeId, Task task) {
        task.setEmployeeId(employeeId);
        if (task.getStatus() == null) task.setStatus("PENDING");
        return taskRepository.save(task);
    }

    public Task completeTask(String employeeId, String taskId) {
        Task task = taskRepository.findByIdAndEmployeeId(taskId, employeeId)
                .orElseThrow(() -> new NoSuchElementException("Task not found"));

        task.setStatus("COMPLETED");
        task.setCompletedAt(LocalDateTime.now());
        taskRepository.save(task);

        // Publish task.completed
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("employeeId", employeeId);
        event.put("taskId",     taskId);
        event.put("title",      task.getTitle());
        event.put("owner",      task.getOwner());
        rabbitTemplate.convertAndSend(EXCHANGE, "task.completed", event);

        // If no pending tasks remain, publish checklist.completed
        long pending = taskRepository.countByEmployeeIdAndStatus(employeeId, "PENDING");
        if (pending == 0) {
            rabbitTemplate.convertAndSend(EXCHANGE, "checklist.completed",
                    Map.of("employeeId", employeeId));
        }

        return task;
    }

    public void deleteTask(String employeeId, String taskId) {
        Task task = taskRepository.findByIdAndEmployeeId(taskId, employeeId)
                .orElseThrow(() -> new NoSuchElementException("Task not found"));
        taskRepository.delete(task);
    }

    public List<Task> generateTemplate(String department) {
        return templateService.generate("TEMPLATE", department, LocalDateTime.now());
    }
}
