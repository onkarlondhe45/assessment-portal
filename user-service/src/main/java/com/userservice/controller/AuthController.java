package com.userservice.controller;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.userservice.requestdtos.AuthRequest;
import com.userservice.responsedtos.AuthResponse;
import com.userservice.utility.CustomUserDetailsService;
import com.userservice.utility.JwtUtils;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

	private final JwtUtils jwtUtils;
	
	private final CustomUserDetailsService customUserDetailsService;

	private final AuthenticationManager authenticationManager;

	@PostMapping("/login")
	public AuthResponse login(@RequestBody AuthRequest authRequest) {
		Authentication authenticate = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(authRequest.username(), authRequest.password()));
		UserDetails userDetails = (UserDetails) authenticate.getPrincipal();
		String token = jwtUtils.generateToken(userDetails.getUsername());
		return new AuthResponse(token);
		
	}

}
