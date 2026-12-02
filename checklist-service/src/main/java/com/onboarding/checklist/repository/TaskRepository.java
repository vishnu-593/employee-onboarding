package com.onboarding.checklist.repository;

import com.onboarding.checklist.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {

    List<Task> findByEmployeeId(String employeeId);

    List<Task> findByOwner(String owner);

    List<Task> findByStatus(String status);

    List<Task> findByEmployeeIdAndStatus(String employeeId, String status);

    List<Task> findByOwnerAndStatus(String owner, String status);

    List<Task> findByStatusAndDueDateBefore(String status, LocalDateTime before);

    long countByEmployeeIdAndStatus(String employeeId, String status);

    Optional<Task> findByIdAndEmployeeId(String id, String employeeId);
}
