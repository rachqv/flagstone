package com.flagstone.api.project;

record FlagResponse(Long id, String name, String description, boolean enabled) {

	static FlagResponse from(Flag flag) {
		return new FlagResponse(flag.getId(), flag.getName(), flag.getDescription(), flag.isEnabled());
	}

}
