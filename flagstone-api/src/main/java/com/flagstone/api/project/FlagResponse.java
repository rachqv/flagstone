package com.flagstone.api.project;

record FlagResponse(Long id, String name, boolean enabled) {

	static FlagResponse from(Flag flag) {
		return new FlagResponse(flag.getId(), flag.getName(), flag.isEnabled());
	}

}
