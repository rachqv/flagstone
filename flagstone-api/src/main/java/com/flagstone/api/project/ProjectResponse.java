package com.flagstone.api.project;

record ProjectResponse(Long id, String name) {

	static ProjectResponse from(Project project) {
		return new ProjectResponse(project.getId(), project.getName());
	}

}
