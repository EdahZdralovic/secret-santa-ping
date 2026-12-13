package com.secretsanta.service;

import com.secretsanta.event.VerificationEmailEvent;
import com.secretsanta.exception.*;
import com.secretsanta.model.User;
import com.secretsanta.repository.UserRepository;
import com.secretsanta.util.EmailUtils;
import com.secretsanta.util.VerificationCodeUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.TransactionDefinition;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailVerificationServiceTest {
   private final UserRepository users = mock(UserRepository.class);
   private final ParticipantLinkService links = mock(ParticipantLinkService.class);
   private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
   private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
   private final EmailVerificationService service = new EmailVerificationService(users, links, events, encoder);
   private User user;

   @BeforeEach
   void setUp() {
      user = new User();
      user.setId(1L);
      user.setEmail("member@example.com");
      when(users.findByEmailForUpdate(user.getEmail())).thenReturn(Optional.of(user));
      ReflectionTestUtils.setField(service, "expirationMinutes", 10L);
   }

   @Test
   void sendsSixDigitCodeAndStoresOnlySlowHash() {
      service.requestVerification(user.getEmail());
      var captor = ArgumentCaptor.forClass(VerificationEmailEvent.class);
      verify(events).publishEvent(captor.capture());
      var event = captor.getValue();
      assertThat(event.code()).matches("[0-9]{6}");
      assertThat(event.expirationMinutes()).isEqualTo(10);
      assertThat(user.getEmailVerificationCodeHash()).isNotEqualTo(event.code());
      assertThat(encoder.matches(event.code(), user.getEmailVerificationCodeHash())).isTrue();
      assertThat(user.getEmailVerificationExpiresAt()).isBetween(Instant.now().plusSeconds(590), Instant.now().plusSeconds(601));
   }

   @Test
   void successfulVerificationClearsCodeAndLinksInvitationsOnlyOnce() {
      setCode("012345");
      service.verifyEmail(user.getEmail(), "012345");
      assertThat(user.isEmailVerified()).isTrue();
      assertThat(user.getEmailVerificationCodeHash()).isNull();
      assertThat(user.getEmailVerificationExpiresAt()).isNull();
      assertThat(user.getEmailVerificationRequestedAt()).isNull();
      service.verifyEmail(user.getEmail(), "012345");
      verify(links, times(1)).linkParticipants(user);
   }

   @Test
   void rejectsExpiredAndMalformedCodes() {
      setCode("012345");
      for (String code : new String[]{"12345", "abcdef", "012345\n"}) {
         assertThatThrownBy(() -> service.verifyEmail(user.getEmail(), code)).isInstanceOf(InvalidVerificationCodeException.class);
      }
      assertThat(user.getEmailVerificationFailedAttempts()).isEqualTo(3);
      user.setEmailVerificationExpiresAt(Instant.now().minusSeconds(1));
      assertThatThrownBy(() -> service.verifyEmail(user.getEmail(), "012345")).isInstanceOf(InvalidVerificationCodeException.class);
      verifyNoInteractions(links);
   }

   @Test
   void codeForDifferentAccountCannotVerifyCurrentAccount() {
      setCode("012345");
      User other = new User();
      other.setEmail("other@example.com");
      other.setEmailVerificationCodeHash(encoder.encode("654321"));
      other.setEmailVerificationExpiresAt(Instant.now().plusSeconds(600));
      when(users.findByEmailForUpdate(other.getEmail())).thenReturn(Optional.of(other));
      assertThatThrownBy(() -> service.verifyEmail(other.getEmail(), "012345")).isInstanceOf(InvalidVerificationCodeException.class);
      assertThat(other.isEmailVerified()).isFalse();
      assertThat(user.isEmailVerified()).isFalse();
      verifyNoInteractions(links);
   }

   @Test
   void fifthFailureInvalidatesCodeAndBlocksVerificationAndResend() {
      setCode("012345");
      for (int i = 0; i < 5; i++) {
         assertThatThrownBy(() -> service.verifyEmail(user.getEmail(), "999999")).isInstanceOf(InvalidVerificationCodeException.class);
      }
      assertThat(user.getEmailVerificationFailedAttempts()).isEqualTo(5);
      assertThat(user.getEmailVerificationCodeHash()).isNull();
      assertThat(user.getEmailVerificationLockedUntil()).isAfter(Instant.now().plusSeconds(890));
      assertThatThrownBy(() -> service.verifyEmail(user.getEmail(), "012345")).isInstanceOf(ConflictException.class);
      assertThatThrownBy(() -> service.requestVerification(user.getEmail())).isInstanceOf(ConflictException.class);
      verifyNoInteractions(events, links);
   }

   @Test
   void allowsNewCodeAfterLockExpires() {
      user.setEmailVerificationFailedAttempts(5);
      user.setEmailVerificationLockedUntil(Instant.now().minusSeconds(1));
      service.requestVerification(user.getEmail());
      assertThat(user.getEmailVerificationFailedAttempts()).isZero();
      assertThat(user.getEmailVerificationLockedUntil()).isNull();
      assertThat(user.getEmailVerificationCodeHash()).isNotNull();
   }

   @Test
   void resendReplacesHashButDoesNotResetAttemptsAndEnforcesCooldown() {
      setCode("012345");
      String previousHash = user.getEmailVerificationCodeHash();
      user.setEmailVerificationFailedAttempts(3);
      service.requestVerification(user.getEmail());
      assertThat(user.getEmailVerificationCodeHash()).isNotEqualTo(previousHash);
      assertThat(user.getEmailVerificationFailedAttempts()).isEqualTo(3);
      assertThatThrownBy(() -> service.requestVerification(user.getEmail())).isInstanceOf(ConflictException.class);
      verify(events, times(1)).publishEvent(any(VerificationEmailEvent.class));
   }

   @Test
   void inactiveAndAlreadyVerifiedAccountsDoNotReceiveCodes() {
      user.setActive(false);
      assertThatThrownBy(() -> service.requestVerification(user.getEmail())).isInstanceOf(InvalidCredentialsException.class);
      user.setActive(true);
      user.setEmailVerified(true);
      service.requestVerification(user.getEmail());
      verifyNoInteractions(events);
   }

   @Test
   void failedAttemptsCommitButUnexpectedFailuresRollBack() {
      setCode("012345");
      var transactionManager = new RecordingTransactionManager();
      var interceptor = new TransactionInterceptor();
      interceptor.setTransactionManager(transactionManager);
      interceptor.setTransactionAttributeSource(new AnnotationTransactionAttributeSource());
      var factory = new ProxyFactory(service);
      factory.setProxyTargetClass(true);
      factory.addAdvice(interceptor);
      var transactionalService = (EmailVerificationService) factory.getProxy();

      assertThatThrownBy(() -> transactionalService.verifyEmail(user.getEmail(), "999999"))
         .isInstanceOf(InvalidVerificationCodeException.class);
      assertThat(transactionManager.commits).isEqualTo(1);
      assertThat(user.getEmailVerificationFailedAttempts()).isEqualTo(1);
      doThrow(new IllegalStateException("Database unavailable")).when(links).linkParticipants(user);
      assertThatThrownBy(() -> transactionalService.verifyEmail(user.getEmail(), "012345"))
         .isInstanceOf(IllegalStateException.class);
      assertThat(transactionManager.rollbacks).isEqualTo(1);
   }

   @Test
   void emailIncludesCodeAndExpiryWithoutSecretLink() {
      String html = EmailUtils.verificationCodeHtml("012345", 10);
      assertThat(html).contains("012345", "10 minutes").doesNotContain("#token=", "href=");
      assertThat(EmailUtils.verificationCodeText("012345", 10)).contains("012345", "10 minutes");
      for (int i = 0; i < 50; i++) {
         assertThat(VerificationCodeUtils.generateCode()).matches("[0-9]{6}");
      }
   }

   private void setCode(String code) {
      user.setEmailVerificationCodeHash(encoder.encode(code));
      user.setEmailVerificationExpiresAt(Instant.now().plusSeconds(600));
   }

   private static class RecordingTransactionManager extends AbstractPlatformTransactionManager {
      int commits;
      int rollbacks;
      protected Object doGetTransaction() { return new Object(); }
      protected void doBegin(Object transaction, TransactionDefinition definition) {}
      protected void doCommit(DefaultTransactionStatus status) { commits++; }
      protected void doRollback(DefaultTransactionStatus status) { rollbacks++; }
   }
}
