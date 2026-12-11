package com.secretsanta.service;

import com.secretsanta.model.SecretSantaParticipant;
import com.secretsanta.model.User;
import com.secretsanta.repository.SecretSantaParticipantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParticipantLinkService{
   private final SecretSantaParticipantRepository participantRepository;

   @Transactional
   public void linkParticipants(User user){
      if(!user.isEmailVerified()){
         return;
      }
      List <SecretSantaParticipant> participants =
         participantRepository.findAllByEmailAndUserIsNull(user.getEmail());
      for(SecretSantaParticipant participant : participants){
         participant.setUser(user);
      }
      participantRepository.saveAll(participants);
   }
}
