package com.notificationservice.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.notificationservice.entity.Notification;
import com.notificationservice.enums.NotificationType;
import com.notificationservice.repository.NotificationRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InAppNotificationService {

	private final NotificationRepository notificationRepository;
	private final NotificationCacheService cacheService;

	public void sendInAppNotification(long userId, String message) {
		Notification notification = Notification.builder().userId(userId).notificationType(NotificationType.IN_APP)
				.message(message).readFlag(false).createdAt(LocalDateTime.now()).build();

		notificationRepository.save(notification);
		cacheService.cacheNotification(userId, notification);
	}

	public List<Notification> getForUser(long userId) {
		return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
	}

	@Transactional
	public void markAsRead(long id) {
		notificationRepository.findById(id).ifPresent(n -> {
			n.setReadFlag(true);
			notificationRepository.save(n); // persist DB
			cacheService.updateNotificationInCache(n.getUserId(), n); // update cache
		});
	}

}
