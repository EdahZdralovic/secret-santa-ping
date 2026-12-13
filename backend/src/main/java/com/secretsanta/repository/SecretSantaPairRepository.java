package com.secretsanta.repository;

import com.secretsanta.model.SecretSantaPair;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SecretSantaPairRepository
   extends JpaRepository<SecretSantaPair, Long> {

   List<SecretSantaPair> findAllByDraw_Id(Long drawId);

   Optional<SecretSantaPair> findByDraw_IdAndGiver_Id(
      Long drawId,
      Long participantId
   );

   long countByDraw_Id(Long drawId);

   @Modifying
   @Query("""
        DELETE FROM SecretSantaPair p
        WHERE p.draw.id = :drawId
        """)
   void deletePairsByDrawId(@Param("drawId") Long drawId);
}