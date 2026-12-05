
package com.smarthire.service;

import java.security.SecureRandom;
import java.util.Base64;
import java.time.Instant;
import com.smarthire.entity.PasswordResetToken;
import com.smarthire.entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.smarthire.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smarthire.repository.PasswordResetTokenRepository;
import com.smarthire.repository.UserRepository;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    private String generateSecureToken() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
   

		@Transactional
		public void forgotPassword(String email) {
		
		    User user = userRepository.findByEmail(email)
		            .orElse(null);
		
		    if (user == null) {
		        return;
		    }
		
		    String tokenValue = generateSecureToken();
		
		    PasswordResetToken resetToken =
		            tokenRepository.findByUserId(user.getId())
		                    .orElseGet(PasswordResetToken::new);
		
		    resetToken.setToken(tokenValue);
		    resetToken.setUser(user);
		    resetToken.setExpiryDate(Instant.now().plusSeconds(900));
		    resetToken.setUsed(false);
		
		    tokenRepository.save(resetToken);
		
		    emailService.sendPasswordResetEmail(email, tokenValue);
		}

    @Transactional
    public void resetPassword(String token, String newPassword) {
    	if (newPassword == null || newPassword.length() < 8
    	        || newPassword.length() > 72) {
    	    throw new IllegalArgumentException(
    	            "Password must be between 8 and 72 characters");
    	}

        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invalid reset token"));

        if (resetToken.isUsed()) {
            throw new IllegalArgumentException("Reset token already used");
        }

        if (resetToken.getExpiryDate().isBefore(Instant.now())) {
            tokenRepository.delete(resetToken);
            throw new IllegalArgumentException("Reset token expired");
        }

        User user = resetToken.getUser();

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
        
    }
}
