package com.secretsanta.service;

import com.secretsanta.dto.request.AddParticipantRequest;
import com.secretsanta.dto.request.CreateDrawRequest;
import com.secretsanta.exception.*;
import com.secretsanta.model.*;
import com.secretsanta.model.enums.DrawStatus;
import com.secretsanta.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecretSantaDrawServiceTest {
   private final SecretSantaDrawRepository draws = mock(SecretSantaDrawRepository.class);
   private final SecretSantaParticipantRepository participants = mock(SecretSantaParticipantRepository.class);
   private final SecretSantaPairRepository pairs = mock(SecretSantaPairRepository.class);
   private final UserRepository users = mock(UserRepository.class);
   private final SecretSantaDrawService service = new SecretSantaDrawService(draws, participants, pairs, users);
   private User organizer;
   private SecretSantaDraw draw;

   @BeforeEach
   void setUp() {
      organizer = new User();
      organizer.setId(1L);
      organizer.setEmail("organizer@example.com");
      draw = new SecretSantaDraw();
      draw.setId(10L);
      draw.setCreatedBy(organizer);
      when(users.findByEmail(organizer.getEmail())).thenReturn(Optional.of(organizer));
      when(draws.findByIdForUpdate(10L)).thenReturn(Optional.of(draw));
   }

   @Test
   void createsDraftWithFloatBudget() {
      when(draws.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
      var result = service.createDraw(request("25.50"), " ORGANIZER@example.com ");
      assertThat(result.title()).isEqualTo("Gift exchange");
      assertThat(result.budget()).isEqualTo(25.5f);
      assertThat(result.status()).isEqualTo(DrawStatus.DRAFT);
      assertThat(result.isOrganizer()).isTrue();
   }

   @Test
   void rejectsInvalidBudgetsBeforeSaving() {
      for (String budget : List.of("-1", "1.001", "100000000", "NaN", "Infinity")) {
         assertThatThrownBy(() -> service.createDraw(request(budget), organizer.getEmail()))
            .isInstanceOf(InvalidRequestException.class);
      }
      verify(draws, never()).save(any());
   }

   @Test
   void onlyOrganizerCanModifyDraw() {
      User other = new User();
      other.setId(2L);
      when(users.findByEmail("other@example.com")).thenReturn(Optional.of(other));
      assertThatThrownBy(() -> service.generatePairs(10L, "other@example.com"))
         .isInstanceOf(ForbiddenOperationException.class);
      verifyNoInteractions(pairs, participants);
   }

   @Test
   void addingParticipantResetsGeneratedPairsAndNormalizesEmail() {
      draw.setGeneratedAt(Instant.now());
      draw.setGeneratedBy(organizer);
      when(participants.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
      var result = service.addParticipant(10L, new AddParticipantRequest(" Guest ", " GUEST@example.com "), organizer.getEmail());
      assertThat(result.email()).isEqualTo("guest@example.com");
      assertThat(result.name()).isEqualTo("Guest");
      assertThat(draw.getGeneratedAt()).isNull();
      assertThat(draw.getGeneratedBy()).isNull();
      verify(pairs).deletePairsByDrawId(10L);
   }

   @Test
   void generatedPairsHaveNoSelfPairingAndCoverEveryParticipant() {
      when(participants.findAllByDraw_Id(10L)).thenReturn(List.of(participant(11L), participant(12L), participant(13L)));
      when(pairs.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
      var result = service.generatePairs(10L, organizer.getEmail());
      assertThat(result).hasSize(3).allSatisfy(pair -> assertThat(pair.giverId()).isNotEqualTo(pair.receiverId()));
      assertThat(result).extracting(pair -> pair.giverId()).containsExactlyInAnyOrder(11L, 12L, 13L);
      assertThat(result).extracting(pair -> pair.receiverId()).containsExactlyInAnyOrder(11L, 12L, 13L);
      assertThat(draw.getGeneratedAt()).isNotNull();
      assertThat(draw.getGeneratedBy()).isSameAs(organizer);
      var order = inOrder(pairs);
      order.verify(pairs).deletePairsByDrawId(10L);
      order.verify(pairs).saveAll(any());
   }

   @Test
   void requiresCompleteGenerationBeforeFinishingAndPreventsLaterEdits() {
      when(participants.findAllByDraw_Id(10L)).thenReturn(List.of(participant(11L), participant(12L)));
      assertThatThrownBy(() -> service.finishDraw(10L, organizer.getEmail())).isInstanceOf(ConflictException.class);
      draw.setGeneratedAt(Instant.now());
      when(pairs.countByDraw_Id(10L)).thenReturn(2L);
      assertThat(service.finishDraw(10L, organizer.getEmail()).status()).isEqualTo(DrawStatus.FINISHED);
      assertThatThrownBy(() -> service.generatePairs(10L, organizer.getEmail())).isInstanceOf(ConflictException.class);
      assertThatThrownBy(() -> service.addParticipant(10L, new AddParticipantRequest("Guest", "guest@example.com"), organizer.getEmail()))
         .isInstanceOf(ConflictException.class);
   }

   @Test
   void rejectsInactiveUser() {
      organizer.setActive(false);
      assertThatThrownBy(() -> service.getMyGroups(organizer.getEmail())).isInstanceOf(InvalidCredentialsException.class);
   }

   @Test
   void membersSeeOnlyTheirRecipientAfterFinishingAndNoPrivateDetails() {
      User member = new User();
      member.setId(2L);
      member.setEmailVerified(true);
      when(users.findByEmail("member@example.com")).thenReturn(Optional.of(member));
      when(draws.findById(10L)).thenReturn(Optional.of(draw));
      var giver = participant(11L);
      giver.setUser(member);
      giver.setEmail("member@example.com");
      var receiver = participant(12L);
      receiver.setEmail("private@example.com");
      when(participants.findAllByDraw_Id(10L)).thenReturn(List.of(giver, receiver));

      var draftDetails = service.getDrawDetails(10L, "member@example.com");
      assertThat(draftDetails.myRecipient()).isNull();
      assertThat(draftDetails.pairs()).isEmpty();
      verifyNoInteractions(pairs);

      draw.setGeneratedAt(Instant.now());
      draw.setFinishedAt(Instant.now());
      var pair = new SecretSantaPair();
      pair.setGiver(giver);
      pair.setReceiver(receiver);
      when(pairs.findByDraw_IdAndGiver_User_Id(10L, 2L)).thenReturn(Optional.of(pair));
      var details = service.getDrawDetails(10L, "member@example.com");
      assertThat(details.myRecipient().id()).isEqualTo(12L);
      assertThat(details.myRecipient().email()).isNull();
      assertThat(details.participants()).allSatisfy(person -> assertThat(person.email()).isNull());
      assertThat(details.pairs()).isEmpty();
      verify(pairs, never()).findAllByDraw_Id(any());
   }

   private CreateDrawRequest request(String budget) {
      return new CreateDrawRequest(" Gift exchange ", null, Float.valueOf(budget), null, null);
   }

   private SecretSantaParticipant participant(Long id) {
      var participant = new SecretSantaParticipant();
      participant.setId(id);
      participant.setDraw(draw);
      participant.setName("Guest " + id);
      return participant;
   }
}
