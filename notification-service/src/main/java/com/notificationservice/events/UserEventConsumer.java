package com.notificationservice.events;

import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notificationservice.service.EmailService;
import com.notificationservice.service.InAppNotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventConsumer {

	private final EmailService emailService;
	private final InAppNotificationService inAppService;
	private final ObjectMapper mapper = new ObjectMapper();

	@KafkaListener(topics = "user-events", groupId = "notification-service-group", containerFactory = "containerFactory")
	public void listenUserEvents(ConsumerRecord<String, String> record, Acknowledgment ack) {
		try {
			log.info("📩 Received event from Kafka: {}", record.value());

			@SuppressWarnings("unchecked")
			Map<String, Object> event = mapper.readValue(record.value(), Map.class);
			String eventType = (String) event.get("eventType");
			String email = (String) event.get("email");
			String username = (String) event.get("username");
			Integer userId = (Integer) event.get("userId");

			switch (eventType) {
			case "USER_REGISTERED":
				// 1. Send welcome email
				emailService.sendEmail(email, "Welcome " + username, "Thank you for registering!");

				// 2. Save in-app notification
				inAppService.sendInAppNotification(userId, "Welcome " + username);

				log.info("Processed USER_REGISTERED event for {}", email);
				break;

			default:
				log.warn("Unknown event type: {}", eventType);
			}

			// ✅ Commit offset only after successful processing
			ack.acknowledge();

		} catch (Exception e) {
			log.error("Failed to process event: {}", record.value(), e);
			// ⚠️ Do NOT ack here → Kafka will retry the message
		}
	}
}
