package com.userservice.service;

import java.util.Map;

import com.userservice.requestdtos.UserRequestDto;
import com.userservice.responsedtos.UserResponseDto;

public interface UserService {

	UserResponseDto registerUser(UserRequestDto userRequestDto);
	UserResponseDto getUserById(long id);
	UserResponseDto updateUserById(UserRequestDto userRequestDto, long id);
	UserResponseDto updateField(long id, Map<String, Object> updates);
	void deleteUser(long id);
}
