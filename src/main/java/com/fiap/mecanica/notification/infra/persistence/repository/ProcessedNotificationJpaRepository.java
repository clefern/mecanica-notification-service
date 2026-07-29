package com.fiap.mecanica.notification.infra.persistence.repository;

import com.fiap.mecanica.notification.infra.persistence.entity.ProcessedNotificationEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedNotificationJpaRepository
    extends JpaRepository<ProcessedNotificationEntity, UUID> {

  boolean existsByEventKey(String eventKey);
}
