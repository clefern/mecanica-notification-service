package com.fiap.mecanica.notification.infra.persistence.repository;

import com.fiap.mecanica.notification.infra.persistence.entity.OsSnapshotEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OsSnapshotJpaRepository extends JpaRepository<OsSnapshotEntity, UUID> {}
