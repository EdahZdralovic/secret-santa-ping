package com.secretsanta.repository;

import com.secretsanta.model.SecretSantaPair;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecretSantaPairRepository
   extends JpaRepository <SecretSantaPair, Long>{
}
