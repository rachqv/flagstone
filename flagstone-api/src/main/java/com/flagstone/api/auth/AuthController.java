package com.flagstone.api.auth;

import java.security.Principal;

import com.flagstone.api.user.UserAccount;
import com.flagstone.api.user.UserAccountRepository;
import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
class AuthController {

	private final UserAccountRepository users;

	private final PasswordEncoder passwordEncoder;

	AuthController(UserAccountRepository users, PasswordEncoder passwordEncoder) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
	}

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	UserResponse signUp(@Valid @RequestBody SignUpRequest request) {
		UserAccount user = new UserAccount(request.email(), passwordEncoder.encode(request.password()));
		try {
			return UserResponse.from(users.saveAndFlush(user));
		}
		catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That email is already registered", ex);
		}
	}

	@GetMapping("/me")
	UserResponse currentUser(Principal principal) {
		return users.findByEmail(principal.getName())
			.map(UserResponse::from)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
	}

}
