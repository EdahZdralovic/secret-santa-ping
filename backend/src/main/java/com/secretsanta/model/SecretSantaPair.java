package com.secretsanta.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "secret_santa_pair")
@Getter
@Setter
@NoArgsConstructor
public class SecretSantaPair {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "draw_id", nullable = false)
   private SecretSantaDraw draw;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "giver_participant_id", nullable = false)
   private SecretSantaParticipant giver;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "receiver_participant_id", nullable = false)
   private SecretSantaParticipant receiver;

   @CreationTimestamp
   @Column(name = "created_at", nullable = false, updatable = false)
   private Instant createdAt;
}
