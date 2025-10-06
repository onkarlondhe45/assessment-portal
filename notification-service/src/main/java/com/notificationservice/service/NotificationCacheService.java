package com.notificationservice.service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.notificationservice.entity.Notification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationCacheService {

	private final RedisTemplate<String, Object> redisTemplate;
	private static final String NOTIFIATION_KEY_PREFIX = "user:notifications:";

	// save notification in cache
	public void cacheNotification(long userId, Notification notification) {
		String key = NOTIFIATION_KEY_PREFIX + userId;
		redisTemplate.opsForList().leftPush(key, notification);
		redisTemplate.expire(key, 24, TimeUnit.HOURS);
	}

	// get all notification
	@SuppressWarnings("unchecked")
	public List<Notification> getNotifications(long userId) {
		String key = NOTIFIATION_KEY_PREFIX + userId;
		List<Object> list = redisTemplate.opsForList().range(key, 0, -1);
		return (List<Notification>) (List<?>) list;
	}

	// clear notification
	public void clearNotification(long userId) {
		String key = NOTIFIATION_KEY_PREFIX + userId;
		redisTemplate.delete(key);
	}

	public void updateNotificationInCache(long userId, Notification updatedNotification) {
		String key = NOTIFIATION_KEY_PREFIX + userId;
		@SuppressWarnings("unchecked")
		List<Notification> notifications = (List<Notification>) redisTemplate.opsForValue().get(key);
		if (notifications != null) {
			for (int i = 0; i < notifications.size(); i++) {
				if (notifications.get(i).getId() == updatedNotification.getId()) {
					notifications.set(i, updatedNotification);
					break;
				}
			}
			redisTemplate.opsForValue().set(key, notifications);
		}
	}
}
