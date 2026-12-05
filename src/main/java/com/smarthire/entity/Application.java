package com.smarthire.entity;

import java.time.Instant;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="applications",
		uniqueConstraints = {
		@UniqueConstraint(
		name="uk_candidate_job",
		columnNames= {"candidate_id","job_id"}
			)
		  }
		)	
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Application {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne
	@JoinColumn(name = "candidate_id", nullable = false)
	private Candidate candidate;

	@ManyToOne
	@JoinColumn(name = "job_id", nullable = false)
	private Job job;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ApplicationStatus status;
	
	@Column(name = "applied_at", nullable = false, updatable = false)
	private Instant appliedAt;

	@PrePersist
	protected void onCreate() {
	    this.appliedAt = Instant.now();
	}
	
	@Column(name="resume_Url",length=500)
	private String resumeUrl;
	
	@Column(name = "recruiter_feedback", columnDefinition = "TEXT")
	private String recruiterFeedback;
}
