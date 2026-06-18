package com.flowops.domain.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens",
        indexes = @Index(name = "idx_rt_user", columnList = "user_id"))
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private Instant expiresAt;

    public RefreshToken() {}

    private RefreshToken(Builder b) {
        this.id = b.id;
        this.token = b.token;
        this.userId = b.userId;
        this.expiresAt = b.expiresAt;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public String getToken() { return token; }
    public UUID getUserId() { return userId; }
    public Instant getExpiresAt() { return expiresAt; }

    public static class Builder {
        private UUID id;
        private String token;
        private UUID userId;
        private Instant expiresAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder token(String token) { this.token = token; return this; }
        public Builder userId(UUID userId) { this.userId = userId; return this; }
        public Builder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }
        public RefreshToken build() { return new RefreshToken(this); }
    }
}
