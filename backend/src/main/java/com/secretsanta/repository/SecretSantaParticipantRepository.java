package com.secretsanta.repository;

import com.secretsanta.model.SecretSantaParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecretSantaParticipantRepository
   extends JpaRepository <SecretSantaParticipant, Long>{
}
