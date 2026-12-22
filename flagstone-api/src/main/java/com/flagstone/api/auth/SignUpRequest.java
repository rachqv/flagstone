package com.flagstone.api.auth;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record SignUpRequest(@NotBlank @Email @Size(max = 254) String email, @NotNull @Size(min = 8) String password) {

	// BCrypt's limit is in bytes, which @Size can't check.
	@AssertTrue
	boolean isPasswordAtMost72Bytes() {
		return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
	}

}
