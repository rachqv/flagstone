package com.flagstone.api.project;

import java.security.Principal;
import java.util.List;

import com.flagstone.api.user.UserAccount;
import com.flagstone.api.user.UserAccountRepository;
import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/projects")
class ProjectController {

	private final ProjectRepository projects;

	private final FlagRepository flags;

	private final UserAccountRepository users;

	ProjectController(ProjectRepository projects, FlagRepository flags, UserAccountRepository users) {
		this.projects = projects;
		this.flags = flags;
		this.users = users;
	}

	@GetMapping
	List<ProjectResponse> listProjects(Principal principal) {
		return projects.findByOwnerEmailOrderByName(principal.getName()).stream().map(ProjectResponse::from).toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ProjectResponse createProject(@Valid @RequestBody ProjectRequest request, Principal principal) {
		UserAccount owner = users.findByEmail(principal.getName())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
		return ProjectResponse.from(projects.save(new Project(owner, request.name())));
	}

	@GetMapping("/{projectId}")
	ProjectResponse getProject(@PathVariable Long projectId, Principal principal) {
		return ProjectResponse.from(findOwnedProject(projectId, principal));
	}

	@PatchMapping("/{projectId}")
	ProjectResponse renameProject(@PathVariable Long projectId, @Valid @RequestBody ProjectRequest request,
			Principal principal) {
		Project project = findOwnedProject(projectId, principal);
		project.rename(request.name());
		return ProjectResponse.from(projects.save(project));
	}

	@DeleteMapping("/{projectId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void deleteProject(@PathVariable Long projectId, Principal principal) {
		projects.delete(findOwnedProject(projectId, principal));
	}

	@GetMapping("/{projectId}/flags")
	List<FlagResponse> listFlags(@PathVariable Long projectId, Principal principal) {
		Project project = findOwnedProject(projectId, principal);
		return flags.findByProjectOrderByName(project).stream().map(FlagResponse::from).toList();
	}

	@PostMapping("/{projectId}/flags")
	@ResponseStatus(HttpStatus.CREATED)
	FlagResponse createFlag(@PathVariable Long projectId, @Valid @RequestBody CreateFlagRequest request,
			Principal principal) {
		Project project = findOwnedProject(projectId, principal);
		return FlagResponse.from(flags.save(new Flag(project, request.name(), request.description())));
	}

	@PatchMapping("/{projectId}/flags/{flagId}")
	FlagResponse updateFlag(@PathVariable Long projectId, @PathVariable Long flagId,
			@Valid @RequestBody UpdateFlagRequest request, Principal principal) {
		Flag flag = findOwnedFlag(projectId, flagId, principal);
		flag.setEnabled(request.enabled());
		return FlagResponse.from(flags.save(flag));
	}

	@DeleteMapping("/{projectId}/flags/{flagId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void deleteFlag(@PathVariable Long projectId, @PathVariable Long flagId, Principal principal) {
		flags.delete(findOwnedFlag(projectId, flagId, principal));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	ProblemDetail handleDuplicateName() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "That name is already taken");
	}

	private Project findOwnedProject(Long projectId, Principal principal) {
		return projects.findByIdAndOwnerEmail(projectId, principal.getName())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	private Flag findOwnedFlag(Long projectId, Long flagId, Principal principal) {
		return flags.findByIdAndProject(flagId, findOwnedProject(projectId, principal))
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

}
