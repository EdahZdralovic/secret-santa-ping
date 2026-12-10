package com.secretsanta.repository;

import com.secretsanta.model.SecretSantaParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SecretSantaParticipantRepository
   extends JpaRepository<SecretSantaParticipant, Long> {

   List<SecretSantaParticipant> findAllByDraw_Id(Long drawId);

   Optional<SecretSantaParticipant> findByDraw_IdAndUser_Id(
      Long drawId,
      Long userId
   );

   Optional<SecretSantaParticipant> findByIdAndDraw_Id(
      Long participantId,
      Long drawId
   );

   boolean existsByDraw_IdAndEmail(
      Long drawId,
      String email
   );

   List<SecretSantaParticipant> findAllByEmailAndUserIsNull(
      String email
   );

   long countByDraw_Id(Long drawId);
}
