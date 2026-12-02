package com.onboarding.notification.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "notifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    private String id;

    @Indexed
    private String employeeId;

    private String recipient;
    private String role;
    private String event;

    @Builder.Default
    private String channel = "email";

    private String subject;
    private String message;

    @Builder.Default
    private boolean delivered = false;

    private LocalDateTime deliveredAt;

    @CreatedDate
    private LocalDateTime createdAt;
}
