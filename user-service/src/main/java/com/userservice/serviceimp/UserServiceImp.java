package com.userservice.serviceimp;

import java.util.Map;

import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.userservice.entity.User;
import com.userservice.event.UserEventPublisher;
import com.userservice.exceptions.UserNotFoundException;
import com.userservice.repository.UserRepository;
import com.userservice.requestdtos.UserRequestDto;
import com.userservice.responsedtos.UserResponseDto;
import com.userservice.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImp implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final UserEventPublisher eventPublisher;

	@Override
	public UserResponseDto registerUser(UserRequestDto userRequestDto) {
		User user = User.builder().username(userRequestDto.getUsername()).email(userRequestDto.getEmail())
				.password(passwordEncoder.encode(userRequestDto.getPassword())).role(userRequestDto.getRole()).build();
		userRepository.save(user);
		UserResponseDto userResponseDto = mapTODto(user);
		// Publish asynchronously
		publishEventAsync(userResponseDto);
		return userResponseDto;
	}

	@Async
	public void publishEventAsync(UserResponseDto userResponseDto) {
		try {
			eventPublisher.publishUserRegisteredEvent(userResponseDto);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
	}

	public UserResponseDto mapTODto(User user) {
		return UserResponseDto.builder().id(user.getId()).username(user.getUsername()).email(user.getEmail())
				.role(user.getRole()).createdAt(user.getCreatedAt()).updatedAt(user.getUpdatedAt()).build();
	}

	@Override
	public UserResponseDto getUserById(long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("user not found with id : " + id));
		return mapTODto(user);
	}

	@Override
	public UserResponseDto updateUserById(UserRequestDto userRequestDto, long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("user not found with id : " + id));
		user.setUsername(userRequestDto.getUsername());
		user.setEmail(userRequestDto.getEmail());
		user.setPassword(userRequestDto.getPassword());

		User updateUser = userRepository.save(user);

		return mapTODto(updateUser);
	}

	@Override
	public UserResponseDto updateField(long id, Map<String, Object> updates) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("user not found with id : " + id));

		updates.forEach((key, value) -> {
			switch (key) {
			case "username" -> user.setUsername((String) value);
			case "email" -> user.setEmail((String) value);
			case "password" -> user.setPassword((String) value);

			default -> throw new IllegalArgumentException("Unexpected value: " + key);
			}
		});
		User saveUser = userRepository.save(user);
		return mapTODto(saveUser);
	}

	@Override
	public void deleteUser(long id) {
		userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("user not found with id : " + id));
		userRepository.deleteById(id);
	}

}
