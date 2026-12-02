package com.onboarding.notification.controller;

import com.onboarding.notification.model.Notification;
import com.onboarding.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;

    @GetMapping("/{employeeId}")
    public List<Notification> getForEmployee(
            @PathVariable String employeeId,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String channel) {

        if (role != null && channel != null)
            return notificationRepository.findByEmployeeIdAndRoleAndChannelOrderByCreatedAtDesc(employeeId, role, channel);
        if (role != null)
            return notificationRepository.findByEmployeeIdAndRoleOrderByCreatedAtDesc(employeeId, role);
        if (channel != null)
            return notificationRepository.findByEmployeeIdAndChannelOrderByCreatedAtDesc(employeeId, channel);
        return notificationRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    @GetMapping
    public List<Notification> getAll(
            @RequestParam(required = false) String event,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String delivered) {

        Boolean deliveredBool = delivered != null ? Boolean.parseBoolean(delivered) : null;

        if (event != null && role != null && deliveredBool != null)
            return notificationRepository.findTop100ByEventAndRoleAndDeliveredOrderByCreatedAtDesc(event, role, deliveredBool);
        if (event != null && deliveredBool != null)
            return notificationRepository.findTop100ByEventAndDeliveredOrderByCreatedAtDesc(event, deliveredBool);
        if (role != null && deliveredBool != null)
            return notificationRepository.findTop100ByRoleAndDeliveredOrderByCreatedAtDesc(role, deliveredBool);
        if (event != null && role != null)
            return notificationRepository.findTop100ByEventAndRoleOrderByCreatedAtDesc(event, role);
        if (event != null)
            return notificationRepository.findTop100ByEventOrderByCreatedAtDesc(event);
        if (role != null)
            return notificationRepository.findTop100ByRoleOrderByCreatedAtDesc(role);
        if (deliveredBool != null)
            return notificationRepository.findTop100ByDeliveredOrderByCreatedAtDesc(deliveredBool);
        return notificationRepository.findTop100ByOrderByCreatedAtDesc();
    }
}
