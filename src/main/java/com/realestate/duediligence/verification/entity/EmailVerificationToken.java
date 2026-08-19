package com.realestate.duediligence.verification.entity;

import com.realestate.duediligence.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "email_verification_tokens",
    indexes = {
        @Index(name = "idx_email_verification_token_hash", columnList = "token_hash")
    }
)
public class EmailVerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "token_hash", nullable = false, length = 255)
    private String tokenHash;

    @Column(name = "expiry_date", nullable = false)
    private Instant expiryDate;

    @Column(name = "used", nullable = false)
    private boolean used = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public EmailVerificationToken() {
    }

    public EmailVerificationToken(UUID id, User user, String tokenHash, Instant expiryDate, boolean used, Instant createdAt) {
        this.id = id;
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiryDate = expiryDate;
        this.used = used;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiryDate);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }

    public Instant getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Instant expiryDate) { this.expiryDate = expiryDate; }

    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static EmailVerificationTokenBuilder builder() { return new EmailVerificationTokenBuilder(); }

    public static class EmailVerificationTokenBuilder {
        private UUID id;
        private User user;
        private String tokenHash;
        private Instant expiryDate;
        private boolean used = false;
        private Instant createdAt;

        public EmailVerificationTokenBuilder id(UUID id) { this.id = id; return this; }
        public EmailVerificationTokenBuilder user(User user) { this.user = user; return this; }
        public EmailVerificationTokenBuilder tokenHash(String tokenHash) { this.tokenHash = tokenHash; return this; }
        public EmailVerificationTokenBuilder expiryDate(Instant expiryDate) { this.expiryDate = expiryDate; return this; }
        public EmailVerificationTokenBuilder used(boolean used) { this.used = used; return this; }
        public EmailVerificationTokenBuilder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        public EmailVerificationToken build() {
            return new EmailVerificationToken(id, user, tokenHash, expiryDate, used, createdAt);
        }
    }
}
