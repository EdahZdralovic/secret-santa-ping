package com.secretsanta.repository;

import com.secretsanta.model.SecretSantaDraw;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecretSantaDrawRepository
   extends JpaRepository <SecretSantaDraw, Long>{
}
