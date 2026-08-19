package com.realestate.duediligence.verification.service;

import com.realestate.duediligence.exception.InvalidTokenException;
import com.realestate.duediligence.user.entity.AccountStatus;
import com.realestate.duediligence.user.entity.User;
import com.realestate.duediligence.user.repository.UserRepository;
import com.realestate.duediligence.verification.entity.EmailVerificationToken;
import com.realestate.duediligence.verification.repository.EmailVerificationTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.email-verification.expiration-ms:86400000}")
    private long verificationExpirationMs;

    public EmailVerificationService(EmailVerificationTokenRepository tokenRepository, UserRepository userRepository) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public String createVerificationToken(User user) {
        List<EmailVerificationToken> activeTokens = tokenRepository.findByUserAndUsedFalse(user);
        for (EmailVerificationToken token : activeTokens) {
            token.setUsed(true);
        }
        tokenRepository.saveAll(activeTokens);

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        String tokenHash = hashToken(rawToken);

        EmailVerificationToken tokenEntity = EmailVerificationToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiryDate(Instant.now().plusMillis(verificationExpirationMs))
                .used(false)
                .build();

        tokenRepository.save(tokenEntity);
        return rawToken;
    }

    @Transactional
    public User verifyEmail(String rawToken) {
        String tokenHash = hashToken(rawToken);

        EmailVerificationToken verificationToken = tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired email verification token"));

        if (verificationToken.isUsed()) {
            throw new InvalidTokenException("Email verification token has already been used");
        }

        if (verificationToken.isExpired()) {
            throw new InvalidTokenException("Email verification token has expired");
        }

        verificationToken.setUsed(true);
        tokenRepository.save(verificationToken);

        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        user.setStatus(AccountStatus.ACTIVE);
        return userRepository.save(user);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm unavailable", e);
        }
    }
}
