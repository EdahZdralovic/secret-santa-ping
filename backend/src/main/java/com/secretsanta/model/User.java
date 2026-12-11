package com.secretsanta.model;

import com.secretsanta.model.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @Column(name = "first_name", nullable = false, length = 100)
   private String firstName;

   @Column(name = "last_name", nullable = false, length = 100)
   private String lastName;

   @Column(nullable = false, unique = true, length = 150)
   private String email;

   @Column(name = "password_hash", nullable = false, length = 255)
   private String passwordHash;

   @Enumerated(EnumType.STRING)
   @Column(nullable = false, length = 20)
   private Role role = Role.EMPLOYEE;

   @Column(name = "is_active", nullable = false)
   private boolean active = true;

   @Column(name = "is_email_verified", nullable = false)
   private boolean emailVerified = false;

   @Column(name = "email_verification_code_hash", length = 100)
   private String emailVerificationCodeHash;

   @Column(name = "email_verification_failed_attempts", nullable = false)
   private int emailVerificationFailedAttempts;

   @Column(name = "email_verification_locked_until")
   private Instant emailVerificationLockedUntil;

   @Column(name = "email_verification_expires_at")
   private Instant emailVerificationExpiresAt;

   @Column(name = "email_verification_requested_at")
   private Instant emailVerificationRequestedAt;

   @CreationTimestamp
   @Column(name = "created_at", nullable = false, updatable = false)
   private Instant createdAt;

   @UpdateTimestamp
   @Column(name = "updated_at")
   private Instant updatedAt;
}
