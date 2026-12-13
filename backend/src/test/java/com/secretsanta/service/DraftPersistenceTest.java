package com.secretsanta.service;

import com.secretsanta.dto.request.AddParticipantRequest;
import com.secretsanta.dto.request.SaveDraftRequest;
import com.secretsanta.exception.ConflictException;
import com.secretsanta.exception.ForbiddenOperationException;
import com.secretsanta.exception.InvalidRequestException;
import com.secretsanta.model.User;
import com.secretsanta.model.enums.DrawStatus;
import com.secretsanta.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class DraftPersistenceTest {
   @Autowired SecretSantaDrawService service;
   @Autowired UserRepository users;
   @Autowired EntityManager entities;

   private void reopen() {
      // Each editor request loads the persisted entities in a fresh persistence context.
      entities.flush();
      entities.clear();
   }

   private String account() {
      var user = new User();
      user.setEmail(UUID.randomUUID() + "@example.com");
      user.setFirstName("Draft");
      user.setLastName("Organizer");
      user.setPasswordHash("unused");
      return users.save(user).getEmail();
   }

   private SaveDraftRequest draft(String location, AddParticipantRequest... people) {
      return new SaveDraftRequest("Winter", "Bring a gift", 20f, null, location, List.of(people));
   }

   @Test
   void resumesDraftsAndInvalidatesOnlyChangedRosters() {
      var email = account();
      long id = service.saveDraft(draft(null), email).draw().id();
      var jane = new AddParticipantRequest("Jane", "jane@example.com");
      var sam = new AddParticipantRequest("Sam", "sam@example.com");
      assertThat(service.updateDraft(id, draft(null, jane), email).participants()).hasSize(1);
      service.updateDraft(id, draft(null, jane, sam), email);
      var generated = service.generatePairs(id, email);
      reopen();
      var moved = service.updateDraft(id, draft("Library", sam, jane), email);
      assertThat(moved.draw().status()).isEqualTo(DrawStatus.GENERATED);
      assertThat(moved.pairs()).containsExactlyInAnyOrderElementsOf(generated);
      assertThat(moved.draw().placeOfExchange()).isEqualTo("Library");

      var renamed = new AddParticipantRequest("Janet", " JANE@example.com ");
      reopen();
      var updated = service.updateDraft(id, draft("Library", renamed, sam), email);
      assertThat(updated.pairs()).isEmpty();
      assertThat(updated.draw().status()).isEqualTo(DrawStatus.DRAFT);
      assertThat(updated.participants()).extracting(p -> p.id())
         .containsExactlyInAnyOrderElementsOf(moved.participants().stream().map(p -> p.id()).toList());

      service.generatePairs(id, email);
      reopen();
      assertThat(service.updateDraft(id, draft("Library", sam), email).pairs()).isEmpty();
      assertThat(service.getDrawDetails(id, email).participants()).hasSize(1);
   }

   @Test
   void rejectsDuplicateNormalizedEmails() {
      var email = account();
      var jane = new AddParticipantRequest("Jane", "jane@example.com");
      assertThatThrownBy(() -> service.saveDraft(draft(null, jane, new AddParticipantRequest("Other", " JANE@example.com ")), email))
         .isInstanceOf(InvalidRequestException.class);
   }

   @Test
   void rejectsEditsFromAnotherAccount() {
      var owner = account();
      var id = service.saveDraft(draft(null), owner).draw().id();
      var other = account();
      assertThatThrownBy(() -> service.updateDraft(id, draft("Library"), other))
         .isInstanceOf(ForbiddenOperationException.class);
   }

   @Test
   void rejectsEditsAfterFinishing() {
      var email = account();
      var request = draft("Library", new AddParticipantRequest("Jane", "jane@example.com"),
         new AddParticipantRequest("Sam", "sam@example.com"));
      var id = service.saveDraft(request, email).draw().id();
      service.generatePairs(id, email);
      service.finishDraw(id, email);
      assertThatThrownBy(() -> service.updateDraft(id, request, email)).isInstanceOf(ConflictException.class);
   }
}
