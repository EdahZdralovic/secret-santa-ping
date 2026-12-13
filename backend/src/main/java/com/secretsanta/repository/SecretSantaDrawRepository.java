package com.secretsanta.repository;

import com.secretsanta.model.SecretSantaDraw;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SecretSantaDrawRepository
   extends JpaRepository<SecretSantaDraw, Long> {

   @Query("""
        SELECT d FROM SecretSantaDraw d
        WHERE d.createdBy.id = :userId
        OR EXISTS (
            SELECT p.id
            FROM SecretSantaParticipant p
            WHERE p.draw.id = d.id
            AND p.user.id = :userId
        )
        ORDER BY d.createdAt DESC
        """)
   List<SecretSantaDraw> findMyGroups(
      @Param("userId") Long userId
   );

   @Lock(LockModeType.PESSIMISTIC_WRITE)
   @Query("SELECT d FROM SecretSantaDraw d WHERE d.id = :id")
   Optional<SecretSantaDraw> findByIdForUpdate(
      @Param("id") Long id
   );
}
