
package com.smarthire.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.smarthire.security.JwtAuthenticationFilter;
import com.smarthire.security.SecurityErrorHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            SecurityErrorHandler securityErrorHandler)
            throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authenticationProvider(authenticationProvider)
            .exceptionHandling(exception -> exception
            	    .authenticationEntryPoint(securityErrorHandler)
            	    .accessDeniedHandler(securityErrorHandler)
            	)
            .addFilterBefore(
            	    jwtAuthenticationFilter,
            	    UsernamePasswordAuthenticationFilter.class
            	)
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/api/auth/**").permitAll()
            	    .requestMatchers("/error").permitAll()
            	    .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
            	    .requestMatchers(
            	    	    "/swagger-ui/**",
            	    	    "/swagger-ui.html",
            	    	    "/v3/api-docs/**"
            	    	).permitAll()
            	    .requestMatchers("/api/users", "/api/users/**").hasRole("ADMIN")
            	    
            	    .requestMatchers(HttpMethod.POST, "/api/companies").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.PUT, "/api/companies/**").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.DELETE, "/api/companies/**").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.GET, "/api/companies", "/api/companies/**")
            	        .hasAnyRole("ADMIN", "RECRUITER", "CANDIDATE")
            	        
            	    .requestMatchers(HttpMethod.POST, "/api/recruiters").hasRole("ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/recruiters/**").hasAnyRole("ADMIN", "RECRUITER")
            .requestMatchers(HttpMethod.PUT, "/api/recruiters/**").hasAnyRole("ADMIN", "RECRUITER")
            	    .requestMatchers(HttpMethod.DELETE, "/api/recruiters/**").hasRole("ADMIN")
            	      
            	    .requestMatchers(HttpMethod.POST, "/api/candidates")
            	        .hasAnyRole("ADMIN", "CANDIDATE")

            	    .requestMatchers(HttpMethod.GET, "/api/candidates")
            	        .hasAnyRole("ADMIN", "RECRUITER")

            	    .requestMatchers(HttpMethod.GET, "/api/candidates/by-user/**")
            	        .hasAnyRole("ADMIN", "CANDIDATE")

            	    .requestMatchers(HttpMethod.GET, "/api/candidates/**")
            	        .hasAnyRole("ADMIN", "RECRUITER", "CANDIDATE")

            	    .requestMatchers(HttpMethod.PUT, "/api/candidates/**")
            	        .hasAnyRole("ADMIN", "CANDIDATE")

            	        .requestMatchers(HttpMethod.DELETE, "/api/candidates/resume")
            	        .hasRole("CANDIDATE")

            	    .requestMatchers(HttpMethod.DELETE, "/api/candidates/**")
            	        .hasRole("ADMIN")  
            	        
            	     // Job rules

            	     // Anyone authenticated can view and search jobs
            	     .requestMatchers(HttpMethod.GET, "/api/jobs", "/api/jobs/**")
            	         .hasAnyRole("ADMIN", "RECRUITER", "CANDIDATE")

            	     // Only ADMIN and RECRUITER can create jobs
            	     .requestMatchers(HttpMethod.POST, "/api/jobs")
            	         .hasAnyRole("ADMIN", "RECRUITER")

            	     // Only ADMIN and RECRUITER can update jobs
            	     .requestMatchers(HttpMethod.PUT, "/api/jobs/**")
            	         .hasAnyRole("ADMIN", "RECRUITER")

            	     // Only ADMIN and RECRUITER can delete jobs
            	     .requestMatchers(HttpMethod.DELETE, "/api/jobs/**")
            	         .hasAnyRole("ADMIN", "RECRUITER")
            	         
            	     
            	      // Application rules

            	      // ADMIN and RECRUITER can view all applications
            	      .requestMatchers(HttpMethod.GET, "/api/applications")
            	          .hasAnyRole("ADMIN", "RECRUITER")

            	      // All three roles can access individual application IDs.
            	      // Ownership is checked inside ApplicationService.
            	      .requestMatchers(HttpMethod.GET, "/api/applications/*")
            	          .hasAnyRole("ADMIN", "RECRUITER", "CANDIDATE")

            	      // ADMIN and CANDIDATE can view applications by candidate ID
            	      .requestMatchers(HttpMethod.GET, "/api/applications/by-candidate/**")
            	          .hasAnyRole("ADMIN", "CANDIDATE")

            	      // ADMIN and RECRUITER can view applications by job ID
            	      .requestMatchers(HttpMethod.GET, "/api/applications/by-job/**")
            	          .hasAnyRole("ADMIN", "RECRUITER")

            	      // ADMIN and CANDIDATE can submit applications
            	      .requestMatchers(HttpMethod.POST, "/api/applications")
            	          .hasAnyRole("ADMIN", "CANDIDATE")

            	      // ADMIN and RECRUITER can update applications
            	      .requestMatchers(HttpMethod.PUT, "/api/applications/**")
            	          .hasAnyRole("ADMIN", "RECRUITER")

            	      // All three roles can delete, subject to ownership checks
            	      .requestMatchers(HttpMethod.DELETE, "/api/applications/**")
            	          .hasAnyRole("ADMIN", "RECRUITER", "CANDIDATE")
            	    .anyRequest().authenticated()
            	);

        return http.build();
    }
}
