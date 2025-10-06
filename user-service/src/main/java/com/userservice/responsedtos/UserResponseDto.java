package com.userservice.responsedtos;

import java.time.LocalDateTime;

import com.userservice.enums.Role;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponseDto {

	private Long id;
	private String username;
	private String email;
	private Role role;
	
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
