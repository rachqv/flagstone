package com.flagstone.api.project;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

interface ProjectRepository extends JpaRepository<Project, Long> {

	List<Project> findByOwnerEmailOrderByName(String email);

	Optional<Project> findByIdAndOwnerEmail(Long id, String email);

}
