package com.userservice.exceptions;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(UserNotFoundException.class)
	public ApiError handleUserNotFoundException(UserNotFoundException ex, HttpServletRequest request) {
		return ApiError.builder().statusCode(HttpStatus.NOT_FOUND).message(ex.getMessage())
				.path(request.getRequestURI()).timestamp(LocalDateTime.now()).build();
	}
}
