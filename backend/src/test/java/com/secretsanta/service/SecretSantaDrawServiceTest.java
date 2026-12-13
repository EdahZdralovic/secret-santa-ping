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
import java.time.LocalDate;
import com.secretsanta.event.SecretSantaAssignmentEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.ArgumentCaptor;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecretSantaDrawServiceTest {
   private final SecretSantaDrawRepository draws = mock(SecretSantaDrawRepository.class);
   private final SecretSantaParticipantRepository participants = mock(SecretSantaParticipantRepository.class);
   private final SecretSantaPairRepository pairs = mock(SecretSantaPairRepository.class);
   private final UserRepository users = mock(UserRepository.class);
   private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
   private final SecretSantaDrawService service = new SecretSantaDrawService(draws, participants, pairs, users, events);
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
      verifyNoInteractions(events);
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
   void rejectsInvalidParticipantEmailsBeforeChangingTheDraw() {
      for (String email : List.of("alex@gmail", "two@@example.com", "a".repeat(150) + "@example.com")) {
         assertThatThrownBy(() -> service.addParticipant(10L, new AddParticipantRequest("Guest", email), organizer.getEmail()))
            .isInstanceOf(InvalidEmailException.class);
      }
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
      verifyNoInteractions(events);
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
      assertThat(draftDetails.participants()).hasSize(2)
         .extracting(person -> person.name())
         .containsExactly("Guest 11", "Guest 12");
      assertThat(draftDetails.participants()).allSatisfy(person -> assertThat(person.email()).isNull());
      assertThat(draftDetails.myRecipient()).isNull();
      assertThat(draftDetails.pairs()).isEmpty();
      verifyNoInteractions(pairs);

      draw.setGeneratedAt(Instant.now());
      draw.setFinishedAt(Instant.now());
      var pair = new SecretSantaPair();
      pair.setGiver(giver);
      pair.setReceiver(receiver);
      when(pairs.findByDraw_IdAndGiver_Id(10L, 11L)).thenReturn(Optional.of(pair));
      var details = service.getDrawDetails(10L, "member@example.com");
      assertThat(details.myRecipient().id()).isEqualTo(12L);
      assertThat(details.myRecipient().email()).isNull();
      assertThat(details.participants()).hasSize(2)
         .allSatisfy(person -> assertThat(person.email()).isNull());
      assertThat(details.pairs()).isEmpty();
      verify(pairs, never()).findAllByDraw_Id(any());
   }

   @Test
   void rejectsPastExchangeDatesBeforeSaving() {
      var request = new CreateDrawRequest("Exchange", null, null, LocalDate.now().minusDays(1), null);
      assertThatThrownBy(() -> service.createDraw(request, organizer.getEmail()))
         .isInstanceOf(InvalidRequestException.class)
         .hasMessage("Exchange date cannot be in the past");
      verifyNoInteractions(draws, events);
   }

   @Test
   void acceptsTodayAndFutureDatesAndPreservesLocation() {
      when(draws.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
      for (LocalDate date : List.of(LocalDate.now(), LocalDate.now().plusDays(1))) {
         var result = service.createDraw(
            new CreateDrawRequest("Exchange", null, null, date, " Office lounge "), organizer.getEmail());
         assertThat(result.exchangeDate()).isEqualTo(date);
         assertThat(result.placeOfExchange()).isEqualTo("Office lounge");
      }
   }

   @Test
   void finishingPublishesAnAssignmentForEveryParticipantOnlyOnce() {
      var first = participant(11L);
      first.setEmail("first@example.com");
      var second = participant(12L);
      second.setEmail("second@example.com");
      var forward = new SecretSantaPair();
      forward.setGiver(first);
      forward.setReceiver(second);
      var reverse = new SecretSantaPair();
      reverse.setGiver(second);
      reverse.setReceiver(first);
      draw.setTitle("Winter exchange");
      draw.setDescription("Bring a wrapped gift");
      draw.setBudget(25f);
      draw.setExchangeDate(LocalDate.now().plusDays(1));
      draw.setPlaceOfExchange("Office lounge");
      organizer.setFirstName("Test");
      organizer.setLastName("Host");
      when(participants.findAllByDraw_Id(10L)).thenReturn(List.of(first, second));
      when(pairs.countByDraw_Id(10L)).thenReturn(2L);
      when(pairs.findAllByDraw_Id(10L)).thenReturn(List.of(forward, reverse));

      assertThatThrownBy(() -> service.finishDraw(10L, organizer.getEmail()))
         .isInstanceOf(ConflictException.class);
      verifyNoInteractions(events);
      draw.setGeneratedAt(Instant.now());
      service.finishDraw(10L, organizer.getEmail());
      assertThatThrownBy(() -> service.finishDraw(10L, organizer.getEmail()))
         .isInstanceOf(ConflictException.class);

      var captured = ArgumentCaptor.forClass(SecretSantaAssignmentEvent.class);
      verify(events, times(2)).publishEvent(captured.capture());
      assertThat(captured.getAllValues()).containsExactly(
         new SecretSantaAssignmentEvent(10L, first.getEmail(), first.getName(), second.getName(),
            draw.getTitle(), draw.getDescription(), "Test Host", 25f, draw.getExchangeDate(), "Office lounge"),
         new SecretSantaAssignmentEvent(10L, second.getEmail(), second.getName(), first.getName(),
            draw.getTitle(), draw.getDescription(), "Test Host", 25f, draw.getExchangeDate(), "Office lounge")
      );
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
