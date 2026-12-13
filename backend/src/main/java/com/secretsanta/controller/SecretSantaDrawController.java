package com.secretsanta.controller;

import com.secretsanta.dto.request.AddParticipantRequest;
import com.secretsanta.dto.request.CreateDrawRequest;
import com.secretsanta.dto.request.SaveDraftRequest;
import com.secretsanta.dto.response.*;
import com.secretsanta.service.SecretSantaDrawService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/draws")
@RequiredArgsConstructor
public class SecretSantaDrawController {

   private final SecretSantaDrawService drawService;

   @PostMapping("/draft")
   public ResponseEntity<DrawDetailsResponse> saveDraft(@RequestBody SaveDraftRequest request, Authentication auth) {
      return ResponseEntity.status(HttpStatus.CREATED).body(drawService.saveDraft(request, auth.getName()));
   }

   @PutMapping("/{drawId}/draft")
   public DrawDetailsResponse updateDraft(@PathVariable Long drawId, @RequestBody SaveDraftRequest request, Authentication auth) {
      return drawService.updateDraft(drawId, request, auth.getName());
   }

   @PostMapping
   public ResponseEntity<DrawResponse> createDraw(
      @RequestBody CreateDrawRequest request,
      Authentication authentication
   ) {
      return ResponseEntity.status(HttpStatus.CREATED)
         .body(drawService.createDraw(request, authentication.getName()));
   }

   @GetMapping
   public ResponseEntity<MyGroupsResponse> getMyGroups(
      Authentication authentication
   ) {
      return ResponseEntity.ok(
         drawService.getMyGroups(authentication.getName())
      );
   }

   @GetMapping("/{drawId}")
   public ResponseEntity<DrawDetailsResponse> getDrawDetails(
      @PathVariable Long drawId,
      Authentication authentication
   ) {
      return ResponseEntity.ok(
         drawService.getDrawDetails(drawId, authentication.getName())
      );
   }

   @PostMapping("/{drawId}/participants")
   public ResponseEntity<ParticipantResponse> addParticipant(
      @PathVariable Long drawId,
      @RequestBody AddParticipantRequest request,
      Authentication authentication
   ) {
      return ResponseEntity.status(HttpStatus.CREATED)
         .body(drawService.addParticipant(drawId, request, authentication.getName()));
   }

   @DeleteMapping("/{drawId}/participants/{participantId}")
   public ResponseEntity<Void> removeParticipant(
      @PathVariable Long drawId,
      @PathVariable Long participantId,
      Authentication authentication
   ) {
      drawService.removeParticipant(drawId, participantId, authentication.getName());

      return ResponseEntity.noContent().build();
   }

   @PostMapping("/{drawId}/generate")
   public ResponseEntity<List<PairResponse>> generatePairs(
      @PathVariable Long drawId,
      Authentication authentication
   ) {
      return ResponseEntity.ok(
         drawService.generatePairs(drawId, authentication.getName())
      );
   }

   @PostMapping("/{drawId}/finish")
   public ResponseEntity<DrawResponse> finishDraw(
      @PathVariable Long drawId,
      Authentication authentication
   ) {
      return ResponseEntity.ok(
         drawService.finishDraw(drawId, authentication.getName())
      );
   }
}
