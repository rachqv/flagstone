package com.flagstone.api.project;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

interface FlagRepository extends JpaRepository<Flag, Long> {

	List<Flag> findByProjectOrderByName(Project project);

	Optional<Flag> findByIdAndProject(Long id, Project project);

}
