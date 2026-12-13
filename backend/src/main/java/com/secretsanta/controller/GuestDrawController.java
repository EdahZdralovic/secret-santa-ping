package com.secretsanta.controller;

import com.secretsanta.dto.request.GuestDrawRequest;
import com.secretsanta.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class GuestDrawController {
   private final EmailService emailService;

   @PostMapping("/api/guest-draws/finish")
   @ResponseStatus(HttpStatus.NO_CONTENT)
   public void finish(@RequestBody GuestDrawRequest request) {
      request.validate();
      try {
         emailService.sendGuestAssignments(request);
      } catch (RestClientException ex) {
         throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not confirm email delivery. Retry this preview.");
      }
   }
}
