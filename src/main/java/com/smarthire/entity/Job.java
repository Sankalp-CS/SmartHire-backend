package com.smarthire.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Job {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@Column(name="title",nullable=false,length=150)
	private String title;
	
	@Column(name="description",columnDefinition = "TEXT")
	private String description;
	
	@Column(name="location",nullable=false)
	private String location ;
	
	@Column(name="salary",nullable=false,precision=20,scale=2)
	private BigDecimal salary;
	
	@ManyToOne
	@JoinColumn(name="company_id",nullable=false)
	private Company company;
	
	@ManyToOne
	@JoinColumn(name = "recruiter_id", nullable = false)
	private Recruiter recruiter;
	
	 @Enumerated(EnumType.STRING)
	 @Column(name = "status", nullable = false)
	 private JobStatus status = JobStatus.OPEN;

	 @Column(name = "expiry_date")
	 private LocalDate expiryDate;
	   
	 @Column(name = "experience_required", nullable = false)
	 private Integer experienceRequired;
	   
	 @Enumerated(EnumType.STRING)
	 @Column(name = "job_type", nullable = false)
	 private JobType jobType;
}
