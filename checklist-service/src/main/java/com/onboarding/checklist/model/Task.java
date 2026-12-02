package com.onboarding.checklist.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "tasks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    @Id
    private String id;

    @Indexed
    private String employeeId;

    private String title;
    private String description;
    private String owner;    // joiner | IT | manager | HR
    private String category;

    @Builder.Default
    private String status = "PENDING";  // PENDING | COMPLETED | OVERDUE

    private LocalDateTime dueDate;
    private LocalDateTime completedAt;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
