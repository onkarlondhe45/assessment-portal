package com.userservice.serviceimp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.userservice.entity.User;
import com.userservice.enums.Role;
import com.userservice.event.UserEventPublisher;
import com.userservice.exceptions.UserNotFoundException;
import com.userservice.repository.UserRepository;
import com.userservice.requestdtos.UserRequestDto;
import com.userservice.responsedtos.UserResponseDto;

@ExtendWith(MockitoExtension.class)
class UserServiceImpTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private UserEventPublisher eventPublisher;

	@Spy
	@InjectMocks
	private UserServiceImp userServiceImp;

	private UserRequestDto userRequestDto;

	@BeforeEach
	void setUp() {
		userRequestDto = UserRequestDto.builder().username("Onkar").email("onkarlondhe04@gmail.com").password("Pass123")
				.role(Role.USER).build();
	}

	@Test
	void registerUserTest() throws JsonProcessingException {
		// Arrange
		String encodedPassword = "EncodedPassword123";
		when(passwordEncoder.encode("Pass123")).thenReturn(encodedPassword);
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		// Act
		UserResponseDto response = userServiceImp.registerUser(userRequestDto);

		// Assert the returned DTO
		assertNotNull(response);
		assertEquals("Onkar", response.getUsername());
		assertEquals("onkarlondhe04@gmail.com", response.getEmail());

		// Verify interactions with mocks
		verify(passwordEncoder).encode("Pass123");
		verify(userRepository).save(any(User.class));
		verify(eventPublisher).publishUserRegisteredEvent(any(UserResponseDto.class));
	}

	@Test
	void getUserById_Success() {
		long userId = 1L;
		User user = User.builder().id(userId).username("Onkar").email("onkarlondhe04@gmail.com").password("Pass123")
				.role(Role.USER).build();

		UserResponseDto expectedDto = UserResponseDto.builder().id(userId).username("Onkar")
				.email("onkarlondhe04@gmail.com").role(Role.USER).build();

		// mock repository
		when(userRepository.findById(userId)).thenReturn(Optional.of(user));
		doReturn(expectedDto).when(userServiceImp).mapTODto(user);

		// act
		UserResponseDto result = userServiceImp.getUserById(userId);

		// assert
		assertNotNull(result);
		assertEquals(expectedDto.getId(), result.getId());
		assertEquals(expectedDto.getEmail(), result.getEmail());

		// verify
		verify(userRepository).findById(userId);
	}

	@Test
	void getUserById_UserNotFound() {
		long userId = 99L;

		// arrange
		when(userRepository.findById(userId)).thenReturn(Optional.empty());

		// act and assert
		UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> userServiceImp.getUserById(userId));

		assertEquals("user not found with id : 99", ex.getMessage());

		// verify
		verify(userRepository).findById(userId);
	}

	@Test
	void updateUserById_Success() {

		long userId = 1L;

		User existingUser = User.builder().id(userId).username("Onkar").email("onkarlondhe04@gmail.com")
				.password("Pass123").role(Role.USER).build();

		UserRequestDto updatedUserRequestDto = UserRequestDto.builder().username("Onkar")
				.email("onkarlondhe04@gmail.com").password("Pass123").role(Role.USER).build();

		User updatedUser = User.builder().id(userId).username("Onkaaar").email("onkarlondhe04@gmail.com")
				.password("Pass123").role(Role.USER).build();

		UserResponseDto expectedResponseDto = UserResponseDto.builder().id(userId).username("Onkaaar")
				.email("onkarlondhe04@gmail.com").role(Role.USER).build();

		// arrange
		when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
		when(userRepository.save(existingUser)).thenReturn(updatedUser);

		// act
		doReturn(expectedResponseDto).when(userServiceImp).mapTODto(updatedUser);
		UserResponseDto updateUserById = userServiceImp.updateUserById(updatedUserRequestDto, userId);

		// assert
		assertNotNull(updateUserById);
		assertEquals(existingUser.getId(), updateUserById.getId());
		assertEquals(existingUser.getEmail(), updateUserById.getEmail());

		// verify
		verify(userRepository).findById(userId);
		verify(userRepository).save(existingUser);
	}

	@Test
	void updateUserById_UserNotFound() {
		long userId = 99L;

		UserRequestDto updatedUserRequestDto = UserRequestDto.builder().username("Onkar")
				.email("onkarlondhe04@gmail.com").password("Pass123").role(Role.USER).build();

		// arrange
		when(userRepository.findById(userId)).thenReturn(Optional.empty());

		// act and assert
		UserNotFoundException ex = assertThrows(UserNotFoundException.class,
				() -> userServiceImp.updateUserById(updatedUserRequestDto, userId));

		assertEquals("user not found with id : 99", ex.getMessage());

		// verify
		verify(userRepository).findById(userId);
	}
	
	@Test
	void deleteUserById_Success() {
		long userId = 1L;
		
		User existingUser = User.builder().id(userId).username("Onkar").email("onkarlondhe04@gmail.com")
				.password("Pass123").role(Role.USER).build();
		//arrange
		when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
		
		//act
		userServiceImp.deleteUser(userId);
		
		//assert and verify
		verify(userRepository).findById(userId);
		verify(userRepository).deleteById(userId);
	}
	
	@Test
	void deleteUserById_UserNotFound() {
		long userId = 99L;
		
		//arrange
		when(userRepository.findById(userId)).thenReturn(Optional.empty());
		
		//act and assert
		UserNotFoundException ex = assertThrows(UserNotFoundException.class, ()-> userServiceImp.deleteUser(userId));
		
		assertEquals("user not found with id : 99", ex.getMessage());
		
		//verify
		verify(userRepository).findById(userId);
		verify(userRepository, never()).deleteById(anyLong());
	}
}
