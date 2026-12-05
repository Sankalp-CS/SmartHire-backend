	package com.smarthire.entity;
	
	import jakarta.persistence.Column;
	import jakarta.persistence.Entity;
	import jakarta.persistence.GeneratedValue;
	import jakarta.persistence.GenerationType;
	import jakarta.persistence.Id;
	import jakarta.persistence.JoinColumn;
	import jakarta.persistence.ManyToOne;
	import jakarta.persistence.OneToOne;
	import jakarta.persistence.Table;
	
	import lombok.AllArgsConstructor;
	import lombok.Getter;
	import lombok.NoArgsConstructor;
	import lombok.Setter;
	
	@Entity
	@Table(name="recruiters")
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class Recruiter {
			@Id
			@GeneratedValue(strategy=GenerationType.IDENTITY)
			private Long id;
			
			@OneToOne
			@JoinColumn(name="user_id",unique=true,nullable=false)
			private User user;
			
			@Column(name = "designation", length = 100)
			private String designation;
			
			@ManyToOne
			@JoinColumn(name="company_id",nullable=false)
			private Company company;
			
	}
	
	
