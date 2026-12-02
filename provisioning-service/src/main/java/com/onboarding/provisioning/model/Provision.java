package com.onboarding.provisioning.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "provisions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Provision {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String employeeId;

    @Column(nullable = false)
    private String tool;

    @Column(nullable = false)
    @Builder.Default
    private String status = "PENDING";

    @Builder.Default
    private int retryCount = 0;

    private LocalDateTime provisionedAt;

    @Column(columnDefinition = "text")
    private String errorMessage;

    @Column(columnDefinition = "text")
    private String manualNote;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
