package com.notificationservice.service;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

	private final EmailService emailService;
	private final InAppNotificationService inAppNotificationService;

	public void sendWelcomeEmail(String username, String email) {
		String subject = "Welcome to Our App," + username + "!";
		String body = "Hi " + username + "\n\nThanks for registering. Enjoy!";
		emailService.sendEmail(email, body, subject);
	}

	public void saveInAppNotification(long userId, String message) {
		inAppNotificationService.sendInAppNotification(userId, message);
	}
}
