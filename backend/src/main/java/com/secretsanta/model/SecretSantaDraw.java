package com.secretsanta.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "secret_santa_draw")
@Getter
@Setter
@NoArgsConstructor
public class SecretSantaDraw {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @Column(nullable = false, length = 150)
   private String title;

   @Column(columnDefinition = "TEXT")
   private String description;

   @Column(name = "budget")
   private Float budget;

   @Column(name = "exchange_date")
   private LocalDate exchangeDate;

   @Column(name = "place_of_exchange", length = 255)
   private String placeOfExchange;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "created_by_id", nullable = false)
   private User createdBy;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "generated_by_id")
   private User generatedBy;

   @Column(name = "generated_at")
   private Instant generatedAt;

   @Column(name = "finished_at")
   private Instant finishedAt;

   @CreationTimestamp
   @Column(name = "created_at", nullable = false, updatable = false)
   private Instant createdAt;

   @UpdateTimestamp
   @Column(name = "updated_at")
   private Instant updatedAt;
}