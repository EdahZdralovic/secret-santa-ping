package com.secretsanta.service;

import com.secretsanta.event.VerificationEmailEvent;
import com.secretsanta.exception.ConflictException;
import com.secretsanta.exception.InvalidCredentialsException;
import com.secretsanta.exception.InvalidVerificationCodeException;
import com.secretsanta.model.User;
import com.secretsanta.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.secretsanta.util.StringConstants.*;
import static com.secretsanta.util.VerificationCodeUtils.*;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {
   private static final int MAX_ATTEMPTS = 5;
   private static final long LOCK_MINUTES = 15;
   private static final long RESEND_COOLDOWN_SECONDS = 60;

   private final UserRepository userRepository;
   private final ParticipantLinkService participantLinkService;
   private final ApplicationEventPublisher eventPublisher;
   private final PasswordEncoder passwordEncoder;

   @Value("${app.email-verification.expiration-minutes:10}")
   private long expirationMinutes;

   @Transactional
   public void requestVerification(String email) {
      User user = getUser(email);
      if (user.isEmailVerified()) return;

      Instant now = Instant.now();
      ensureNotLocked(user, now);
      if (user.getEmailVerificationRequestedAt() != null &&
         user.getEmailVerificationRequestedAt().plusSeconds(RESEND_COOLDOWN_SECONDS).isAfter(now)) {
         throw new ConflictException(VERIFICATION_RESEND_TOO_SOON);
      }
      if (expirationMinutes < 1 || expirationMinutes > 15) {
         throw new IllegalStateException("Verification code expiry must be between 1 and 15 minutes");
      }

      String code = generateCode();
      user.setEmailVerificationCodeHash(passwordEncoder.encode(code));
      user.setEmailVerificationExpiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES));
      user.setEmailVerificationRequestedAt(now);
      // Do not reset failed attempts on resend; it must not bypass the guess limit.
      userRepository.save(user);
      eventPublisher.publishEvent(new VerificationEmailEvent(user.getEmail(), code, expirationMinutes));
   }

   @Transactional(noRollbackFor = InvalidVerificationCodeException.class)
   public void verifyEmail(String email, String code) {
      User user = getUser(email);
      if (user.isEmailVerified()) return;

      Instant now = Instant.now();
      ensureNotLocked(user, now);
      if (user.getEmailVerificationCodeHash() == null ||
         user.getEmailVerificationExpiresAt() == null ||
         !user.getEmailVerificationExpiresAt().isAfter(now)) {
         throw new InvalidVerificationCodeException(INVALID_VERIFICATION_CODE);
      }

      if (!isValidCode(code) || !passwordEncoder.matches(code, user.getEmailVerificationCodeHash())) {
         recordFailedAttempt(user, now);
         throw new InvalidVerificationCodeException(
            user.getEmailVerificationLockedUntil() != null
               ? VERIFICATION_ATTEMPTS_EXCEEDED : INVALID_VERIFICATION_CODE
         );
      }

      user.setEmailVerified(true);
      user.setEmailVerificationCodeHash(null);
      user.setEmailVerificationExpiresAt(null);
      user.setEmailVerificationRequestedAt(null);
      user.setEmailVerificationFailedAttempts(0);
      user.setEmailVerificationLockedUntil(null);
      userRepository.save(user);
      participantLinkService.linkParticipants(user);
   }

   private void ensureNotLocked(User user, Instant now) {
      Instant lockedUntil = user.getEmailVerificationLockedUntil();
      if (lockedUntil == null) return;
      if (lockedUntil.isAfter(now)) {
         throw new ConflictException(VERIFICATION_ATTEMPTS_EXCEEDED);
      }
      user.setEmailVerificationFailedAttempts(0);
      user.setEmailVerificationLockedUntil(null);
   }

   private void recordFailedAttempt(User user, Instant now) {
      int attempts = user.getEmailVerificationFailedAttempts() + 1;
      user.setEmailVerificationFailedAttempts(attempts);
      if (attempts >= MAX_ATTEMPTS) {
         user.setEmailVerificationLockedUntil(now.plus(LOCK_MINUTES, ChronoUnit.MINUTES));
         user.setEmailVerificationCodeHash(null);
         user.setEmailVerificationExpiresAt(null);
      }
      userRepository.save(user);
   }

   private User getUser(String email) {
      return userRepository.findByEmailForUpdate(email)
         .filter(User::isActive)
         .orElseThrow(InvalidCredentialsException::new);
   }
}
