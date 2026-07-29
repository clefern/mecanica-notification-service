package com.fiap.mecanica.notification.infra.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "processed_notifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedNotificationEntity {

  @Id
  private UUID id;

  @Column(name = "event_key", nullable = false, unique = true)
  private String eventKey;

  @Column(name = "processed_at", nullable = false)
  private LocalDateTime processedAt;
}
