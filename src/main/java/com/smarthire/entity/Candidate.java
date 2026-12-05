package com.smarthire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="candidates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Candidate {
		@Id
		@GeneratedValue(strategy=GenerationType.IDENTITY)
		private Long id;
		
		@OneToOne
		@JoinColumn(name="user_id",unique=true,nullable=false)
		private User user;
		
		@Column(name = "resumeUrl", length = 500)
		private String resumeUrl;
		
		@Column(name = "skills", length = 1000)
		private String skills;
		
		@Min(0)
		@Column(name = "experience")
		private Integer experience;
}
