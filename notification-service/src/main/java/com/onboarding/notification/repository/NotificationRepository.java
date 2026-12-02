package com.onboarding.notification.repository;

import com.onboarding.notification.model.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {

    List<Notification> findByEmployeeIdOrderByCreatedAtDesc(String employeeId);
    List<Notification> findByEmployeeIdAndRoleOrderByCreatedAtDesc(String employeeId, String role);
    List<Notification> findByEmployeeIdAndChannelOrderByCreatedAtDesc(String employeeId, String channel);
    List<Notification> findByEmployeeIdAndRoleAndChannelOrderByCreatedAtDesc(String employeeId, String role, String channel);
    List<Notification> findTop100ByOrderByCreatedAtDesc();
    List<Notification> findTop100ByEventOrderByCreatedAtDesc(String event);
    List<Notification> findTop100ByRoleOrderByCreatedAtDesc(String role);
    List<Notification> findTop100ByDeliveredOrderByCreatedAtDesc(boolean delivered);
    List<Notification> findTop100ByEventAndRoleOrderByCreatedAtDesc(String event, String role);
    List<Notification> findTop100ByEventAndDeliveredOrderByCreatedAtDesc(String event, boolean delivered);
    List<Notification> findTop100ByRoleAndDeliveredOrderByCreatedAtDesc(String role, boolean delivered);
    List<Notification> findTop100ByEventAndRoleAndDeliveredOrderByCreatedAtDesc(String event, String role, boolean delivered);
}
