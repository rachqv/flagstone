package com.flagstone.api.status;

import java.time.Instant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/status")
class StatusController {

	@GetMapping
	StatusResponse status() {
		return new StatusResponse("Hello from Spring Boot", Instant.now());
	}

	record StatusResponse(String message, Instant serverTime) {
	}

}
