package com.smarthire.entity;

import java.time.Instant;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name="users")
public class User {
		@Id
		@GeneratedValue(strategy=GenerationType.IDENTITY)
		private Long id;
		
		@Column(nullable=false,length=155, name="full_name")
		private String fullname;
		
		@Column(nullable=false, unique=true, length=255)
		private String email;
		
		@Column(nullable=false, name="password_hash")
		private String passwordHash;
		
		@Enumerated(EnumType.STRING)
		@Column(nullable=false)
		private Role role;
		
		@Column(nullable=false,name="created_at",updatable=false)
		private Instant createdAt;
		
		@Column(nullable=false,name="updated_at")
		private Instant updatedAt;
		
		@PrePersist
		protected void create() {
			Instant now=Instant.now();
			this.createdAt=now;
			this.updatedAt=now;
		}
		
		@PreUpdate
		protected void onUpdate() {
	        this.updatedAt = Instant.now();
	    }
		@Column(name = "token_version", nullable = false)
		private Long tokenVersion = 0L;
		
}
