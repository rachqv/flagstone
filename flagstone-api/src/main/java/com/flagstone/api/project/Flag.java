package com.flagstone.api.project;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "flags")
class Flag {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	private Project project;

	private String name;

	private boolean enabled;

	private Instant createdAt;

	protected Flag() {
	}

	Flag(Project project, String name) {
		this.project = project;
		this.name = name;
		this.createdAt = Instant.now();
	}

	Long getId() {
		return id;
	}

	String getName() {
		return name;
	}

	boolean isEnabled() {
		return enabled;
	}

	void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

}
