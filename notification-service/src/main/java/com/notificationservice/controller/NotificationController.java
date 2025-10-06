package com.notificationservice.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.notificationservice.entity.Notification;
import com.notificationservice.repository.NotificationRepository;
import com.notificationservice.service.InAppNotificationService;
import com.notificationservice.service.NotificationCacheService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

	private final InAppNotificationService appNotificationService;
	private final NotificationRepository notificationRepository;
	private final NotificationCacheService cacheService;

	@GetMapping("/in-app/{userId}")
	public List<Notification> getInAppNotification(@PathVariable("userId") long userId) {
		List<Notification> notifications = cacheService.getNotifications(userId);

		if (notifications == null || notifications.isEmpty()) {
			notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
			notifications.forEach(n -> cacheService.cacheNotification(userId, n));
		}

		return notifications;
	}

	@PostMapping("/{id}/read")
	public void markRead(@PathVariable("id") long id) {
		appNotificationService.markAsRead(id);
	}

}
