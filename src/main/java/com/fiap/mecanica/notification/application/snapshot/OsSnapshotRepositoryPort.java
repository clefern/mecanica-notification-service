package com.fiap.mecanica.notification.application.snapshot;

import java.util.Optional;
import java.util.UUID;

public interface OsSnapshotRepositoryPort {

  void salvar(OsSnapshot snapshot);

  Optional<OsSnapshot> buscarPorOsId(UUID osId);
}
