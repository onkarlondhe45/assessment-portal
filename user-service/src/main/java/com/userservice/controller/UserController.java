package com.userservice.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.userservice.requestdtos.UserRequestDto;
import com.userservice.responsedtos.UserResponseDto;
import com.userservice.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@PostMapping("/create")
	public ResponseEntity<UserResponseDto> registerUser(@RequestBody UserRequestDto userRequestDto) {
		UserResponseDto registerUser = userService.registerUser(userRequestDto);
		if (registerUser != null) {
			return new ResponseEntity<>(registerUser, HttpStatus.CREATED);
		} else {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@GetMapping("/getById/{id}")
	public ResponseEntity<UserResponseDto> getByUserId(@PathVariable("id") long id) {
		UserResponseDto user = userService.getUserById(id);
		if (user != null) {
			return new ResponseEntity<>(user, HttpStatus.CREATED);
		} else {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@PutMapping("/updateById/{id}")
	public ResponseEntity<UserResponseDto> updateUserById(@RequestBody UserRequestDto userRequestDto,
			@PathVariable("id") long id) {
		UserResponseDto updateUserById = userService.updateUserById(userRequestDto, id);
		if (updateUserById != null) {
			return new ResponseEntity<>(updateUserById, HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@PatchMapping("/updateField/{id}")
	public ResponseEntity<UserResponseDto> updateField(@PathVariable("id") long id,
			@RequestBody Map<String, Object> updates) {
		UserResponseDto updateField = userService.updateField(id, updates);
		return new ResponseEntity<>(updateField, HttpStatus.OK);
	}
	
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> deleteUserById(@PathVariable("id") long id) {
		userService.deleteUser(id);
		return new ResponseEntity<>("user with id : "+ id + " deleted successfully...!", HttpStatus.OK);
	}
}
