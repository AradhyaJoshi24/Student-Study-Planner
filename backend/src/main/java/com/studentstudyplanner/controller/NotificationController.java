package com.studentstudyplanner.controller;

import com.studentstudyplanner.dto.NotificationResponse;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> findNotifications(@AuthenticationPrincipal User user) {
        return notificationService.findNotifications(user);
    }
}
