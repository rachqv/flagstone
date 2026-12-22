package com.flagstone.api.project;

import java.time.Instant;

import com.flagstone.api.user.UserAccount;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "projects")
class Project {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	private UserAccount owner;

	private String name;

	private Instant createdAt;

	protected Project() {
	}

	Project(UserAccount owner, String name) {
		this.owner = owner;
		rename(name);
		this.createdAt = Instant.now();
	}

	Long getId() {
		return id;
	}

	String getName() {
		return name;
	}

	void rename(String name) {
		this.name = name.strip();
	}

}
