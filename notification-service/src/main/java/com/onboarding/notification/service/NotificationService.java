package com.onboarding.notification.service;

import com.onboarding.notification.model.Notification;
import com.onboarding.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String gmailUser;

    public Notification saveAndDeliver(Notification notification) {
        Notification saved = notificationRepository.save(notification);
        deliver(saved);
        return saved;
    }

    private void deliver(Notification n) {
        boolean isEmail = "email".equals(n.getChannel()) || "both".equals(n.getChannel());
        boolean isInApp = "in-app".equals(n.getChannel()) || "both".equals(n.getChannel());

        if (isEmail) {
            sendEmail(n.getRecipient(), n.getSubject(), n.getMessage());
        }
        if (isInApp) {
            log.info("[IN-APP] To: {} | {}", n.getRecipient(), n.getSubject());
        }

        n.setDelivered(true);
        n.setDeliveredAt(LocalDateTime.now());
        notificationRepository.save(n);
    }

    private void sendEmail(String to, String subject, String text) {
        if (gmailUser == null || gmailUser.isBlank()) {
            log.info("[EMAIL not configured] To: {} | {}", to, subject);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom("Onboarding System <" + gmailUser + ">");
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(text);
            mailSender.send(msg);
            log.info("[EMAIL sent] To: {} | {}", to, subject);
        } catch (Exception e) {
            log.error("[EMAIL failed] To: {} | {}", to, e.getMessage());
        }
    }
}
