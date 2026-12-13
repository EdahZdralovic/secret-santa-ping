package com.secretsanta.service;

import com.secretsanta.model.*;
import com.secretsanta.event.SecretSantaAssignmentEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.secretsanta.repository.*;
import com.secretsanta.dto.request.*;
import com.secretsanta.dto.response.*;
import com.secretsanta.exception.*;
import com.secretsanta.model.enums.DrawStatus;
import com.secretsanta.mapper.DrawMapper;
import com.secretsanta.util.SecretSantaGenerator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import static com.secretsanta.util.ValidationUtils.normalizeEmail;

import static com.secretsanta.mapper.DrawMapper.*;
import static com.secretsanta.util.DrawUtils.*;
import static com.secretsanta.util.DrawValidator.*;
import static com.secretsanta.util.StringConstants.*;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SecretSantaDrawService {

   private final SecretSantaDrawRepository drawRepository;
   private final SecretSantaParticipantRepository participantRepository;
   private final SecretSantaPairRepository pairRepository;
   private final UserRepository userRepository;
   private final ApplicationEventPublisher eventPublisher;

   @Transactional
   public DrawResponse createDraw(CreateDrawRequest request, String email) {

      User user = getCurrentUser(email);
      SecretSantaDraw draw = new SecretSantaDraw();
      updateExchangeDetails(draw, request);
      draw.setCreatedBy(user);

      SecretSantaDraw saved = drawRepository.save(draw);

      return toDrawResponse(saved, user, List.of());
   }

   private void updateExchangeDetails(SecretSantaDraw draw, CreateDrawRequest request) {
      validateDraw(request);
      draw.setTitle(request.title().trim());
      draw.setDescription(request.description());
      draw.setBudget(request.budget());
      draw.setExchangeDate(request.exchangeDate());
      draw.setPlaceOfExchange(request.placeOfExchange() == null || request.placeOfExchange().isBlank()
         ? null : request.placeOfExchange().trim());
   }

   private Map<String, AddParticipantRequest> validatedParticipants(SaveDraftRequest request) {
      if (request == null || request.participants() == null) {
         throw new InvalidRequestException("A participant list is required");
      }
      var requested = new LinkedHashMap<String, AddParticipantRequest>();
      for (var person : request.participants()) {
         validateParticipant(person);
         if (requested.put(normalizeEmail(person.email()), person) != null) {
            throw new InvalidRequestException(PARTICIPANT_ALREADY_EXISTS);
         }
      }
      return requested;
   }

   @Transactional
   public DrawDetailsResponse saveDraft(SaveDraftRequest request, String email) {
      var requested = validatedParticipants(request);
      var organizer = getCurrentUser(email);
      var draw = new SecretSantaDraw();
      updateExchangeDetails(draw, request.toCreateDrawRequest());
      draw.setCreatedBy(organizer);
      draw = drawRepository.save(draw);
      for (var entry : requested.entrySet()) {
         saveParticipant(draw, entry.getValue(), entry.getKey());
      }
      return getDrawDetails(draw.getId(), email);
   }

   @Transactional
   public DrawDetailsResponse updateDraft(Long drawId, SaveDraftRequest request, String email) {
      var draw = getOwnedDraw(drawId, getCurrentUser(email));
      ensureNotFinished(draw);
      var requested = validatedParticipants(request);
      updateExchangeDetails(draw, request.toCreateDrawRequest());
      var existing = participantRepository.findAllByDraw_Id(drawId);
      boolean rosterChanged = existing.size() != requested.size() || existing.stream().anyMatch(person -> {
         var match = requested.get(normalizeEmail(person.getEmail()));
         return match == null || !person.getName().equals(match.name().trim());
      });
      if (rosterChanged) {
         resetGeneratedPairs(draw);
         for (var person : existing) {
            var match = requested.remove(normalizeEmail(person.getEmail()));
            if (match == null) participantRepository.delete(person);
            else person.setName(match.name().trim());
         }
         participantRepository.flush();
         for (var entry : requested.entrySet()) {
            saveParticipant(draw, entry.getValue(), entry.getKey());
         }
      }
      return getDrawDetails(drawId, email);
   }

   @Transactional
   public ParticipantResponse addParticipant(
      Long drawId,
      AddParticipantRequest request,
      String email
   ) {
      User organizer = getCurrentUser(email);

      SecretSantaDraw draw = getOwnedDraw(drawId, organizer);

      ensureNotFinished(draw);
      validateParticipant(request);

      String participantEmail =
         normalizeEmail(request.email());

      if (participantRepository.existsByDraw_IdAndEmail(drawId, participantEmail)) {
         throw new ConflictException(PARTICIPANT_ALREADY_EXISTS);
      }

      resetGeneratedPairs(draw);

      return toParticipantResponse(saveParticipant(draw, request, participantEmail), true);
   }

   private SecretSantaParticipant saveParticipant(SecretSantaDraw draw, AddParticipantRequest request, String participantEmail) {
      User existingUser = userRepository.findByEmail(participantEmail)
         .filter(User::isEmailVerified)
         .orElse(null);

      SecretSantaParticipant participant = new SecretSantaParticipant();

      participant.setDraw(draw);
      participant.setName(request.name().trim());
      participant.setEmail(participantEmail);
      participant.setUser(existingUser);

      return participantRepository.save(participant);
   }

   @Transactional
   public void removeParticipant(
      Long drawId,
      Long participantId,
      String email
   ) {
      User organizer = getCurrentUser(email);

      SecretSantaDraw draw = getOwnedDraw(drawId, organizer);

      ensureNotFinished(draw);

      SecretSantaParticipant participant = participantRepository
         .findByIdAndDraw_Id(participantId, drawId)
         .orElseThrow(() ->
            new ResourceNotFoundException(PARTICIPANT_NOT_FOUND)
         );

      resetGeneratedPairs(draw);

      participantRepository.delete(participant);
   }

   @Transactional
   public List<PairResponse> generatePairs(Long drawId, String email) {

      User organizer = getCurrentUser(email);

      SecretSantaDraw draw = getOwnedDraw(drawId, organizer);

      ensureNotFinished(draw);

      List<SecretSantaParticipant> participants =
         participantRepository.findAllByDraw_Id(drawId);

      if (participants.size() < 2) {
         throw new InvalidRequestException(NOT_ENOUGH_PARTICIPANTS);
      }

      pairRepository.deletePairsByDrawId(drawId);

      List<SecretSantaPair> pairs =
         SecretSantaGenerator.generate(draw, participants);

      List<SecretSantaPair> savedPairs =
         pairRepository.saveAll(pairs);

      draw.setGeneratedAt(Instant.now());
      draw.setGeneratedBy(organizer);

      return savedPairs.stream()
         .map(DrawMapper::toPairResponse)
         .toList();
   }

   @Transactional
   public DrawResponse finishDraw(Long drawId, String email) {

      User organizer = getCurrentUser(email);

      SecretSantaDraw draw = getOwnedDraw(drawId, organizer);

      ensureNotFinished(draw);

      List<SecretSantaParticipant> participants =
         participantRepository.findAllByDraw_Id(drawId);

      if (draw.getGeneratedAt() == null ||
         participants.size() < 2 ||
         pairRepository.countByDraw_Id(drawId) != participants.size()) {

         throw new ConflictException(DRAW_NOT_GENERATED);
      }

      draw.setFinishedAt(Instant.now());

      for (SecretSantaPair pair : pairRepository.findAllByDraw_Id(drawId)) {
         eventPublisher.publishEvent(new SecretSantaAssignmentEvent(
            draw.getId(),
            pair.getGiver().getEmail(),
            pair.getGiver().getName(),
            pair.getReceiver().getName(),
            draw.getTitle(),
            draw.getDescription(),
            organizer.getFirstName() + " " + organizer.getLastName(),
            draw.getBudget(),
            draw.getExchangeDate(),
            draw.getPlaceOfExchange()
         ));
      }

      return toDrawResponse(draw, organizer, participants);
   }

   public MyGroupsResponse getMyGroups(String email) {

      User user = getCurrentUser(email);

      List<SecretSantaDraw> groups =
         drawRepository.findMyGroups(user.getId());

      List<DrawResponse> createdGroups = new ArrayList<>();
      List<DrawResponse> invitedGroups = new ArrayList<>();

      for (SecretSantaDraw draw : groups) {

         List<SecretSantaParticipant> participants =
            participantRepository.findAllByDraw_Id(draw.getId());

         DrawResponse response =
            toDrawResponse(draw, user, participants);

         if (isOrganizer(draw, user)) {
            createdGroups.add(response);
         } else if (isParticipant(participants, user)) {
            invitedGroups.add(response);
         }
      }

      return new MyGroupsResponse(createdGroups, invitedGroups);
   }

   public DrawDetailsResponse getDrawDetails(Long drawId, String email) {

      User user = getCurrentUser(email);

      SecretSantaDraw draw = drawRepository.findById(drawId)
         .orElseThrow(() ->
            new ResourceNotFoundException(DRAW_NOT_FOUND)
         );

      List<SecretSantaParticipant> participants =
         participantRepository.findAllByDraw_Id(drawId);

      boolean organizer = isOrganizer(draw, user);
      boolean member = isParticipant(participants, user);

      Long currentParticipantId = findParticipantId(
         participants,
         user.getId()
      );

      Long organizerParticipantId = findParticipantId(
         participants,
         draw.getCreatedBy().getId()
      );

      if (!organizer && !member) {
         throw new ForbiddenOperationException(DRAW_ACCESS_DENIED);
      }

      List<ParticipantResponse> participantResponses = participants.stream()
         .map(participant -> toParticipantResponse(participant, organizer))
         .toList();

      List<PairResponse> pairs = List.of();
      ParticipantResponse myRecipient = null;

      if (organizer) {
         pairs = pairRepository.findAllByDraw_Id(drawId)
            .stream()
            .map(DrawMapper::toPairResponse)
            .toList();
      }

      if (member && getDrawStatus(draw) == DrawStatus.FINISHED) {

         if (currentParticipantId != null) {
            myRecipient = pairRepository
               .findByDraw_IdAndGiver_Id(drawId, currentParticipantId)
               .filter(pair -> !pair.getReceiver().getId().equals(currentParticipantId))
               .map(pair -> toParticipantResponse(pair.getReceiver(), false))
               .orElse(null);
         }
      }

      return new DrawDetailsResponse(
         toDrawResponse(draw, user, participants),
         participantResponses,
         pairs,
         myRecipient,
         organizerParticipantId,
         currentParticipantId
      );
   }

   private User getCurrentUser(String email) {
      if (email == null || email.isBlank()) {
         throw new InvalidCredentialsException();
      }

      return userRepository.findByEmail(normalizeEmail(email))
         .filter(User::isActive)
         .orElseThrow(InvalidCredentialsException::new);
   }

   private SecretSantaDraw getOwnedDraw(Long drawId, User organizer) {
      SecretSantaDraw draw = drawRepository.findByIdForUpdate(drawId)
         .orElseThrow(() -> new ResourceNotFoundException(DRAW_NOT_FOUND));

      if (!isOrganizer(draw, organizer)) {
         throw new ForbiddenOperationException(DRAW_ACCESS_DENIED);
      }

      return draw;
   }

   private void resetGeneratedPairs(SecretSantaDraw draw) {
      pairRepository.deletePairsByDrawId(draw.getId());
      draw.setGeneratedAt(null);
      draw.setGeneratedBy(null);
   }

   private Long findParticipantId(
      List<SecretSantaParticipant> participants,
      Long userId
   ) {
      return participants.stream()
         .filter(p -> p.getUser() != null)
         .filter(p -> p.getUser().getId().equals(userId))
         .map(SecretSantaParticipant::getId)
         .findFirst()
         .orElse(null);
   }
}
