package com.apigatewayservice.utility;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter implements GlobalFilter {

	@Autowired
	private JwtUtils jwtUtils;

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String path = exchange.getRequest().getURI().getPath();
		System.out.println("Incoming request path: " + path); // <-- log ALL requests

		// Bypass public endpoints
		if (path.startsWith("/auth/") || path.equals("/api/v1/users/create")) {
			System.out.println("Public path, bypass JWT: " + path);
			return chain.filter(exchange);
		}

		// 2. Get JWT from Authorization header
		String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		String token = authHeader.substring(7);

		try {
			String username = jwtUtils.extractUsername(token);

			if (!jwtUtils.validateToken(token, username)) {
				exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
				return exchange.getResponse().setComplete();
			}

			// 3. Forward username to downstream services
			ServerHttpRequest modifiedRequest = exchange.getRequest().mutate().header("X-User-Name", username).build();
			return chain.filter(exchange.mutate().request(modifiedRequest).build());

		} catch (Exception e) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}
	}

}
