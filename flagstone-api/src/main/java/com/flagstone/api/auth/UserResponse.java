package com.flagstone.api.auth;

import com.flagstone.api.user.UserAccount;

record UserResponse(Long id, String email) {

	static UserResponse from(UserAccount user) {
		return new UserResponse(user.getId(), user.getEmail());
	}

}
