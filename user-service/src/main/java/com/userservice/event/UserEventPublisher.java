package com.userservice.event;

import java.util.Map;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.userservice.responsedtos.UserResponseDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserEventPublisher {

	private final KafkaTemplate<String, String> kafkaTemplate; 
	private final ObjectMapper objectMapper;

	public void publishUserRegisteredEvent(UserResponseDto dto) throws JsonProcessingException {
		Map<String, Object> event = Map.of("eventType", "USER_REGISTERED", "userId", dto.getId(), "username",
				dto.getUsername(), "email", dto.getEmail(), "createdAt", dto.getCreatedAt(), "updatedAt",
				dto.getUpdatedAt());
		objectMapper.registerModule(new JavaTimeModule()); // handle Java 8 date/time types

		String message = objectMapper.writeValueAsString(event);
		kafkaTemplate.send("user-events", message);
	}
}
