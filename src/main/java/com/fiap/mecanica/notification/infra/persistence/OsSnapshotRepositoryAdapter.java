package com.fiap.mecanica.notification.infra.persistence;

import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshotRepositoryPort;
import com.fiap.mecanica.notification.infra.persistence.entity.OsSnapshotEntity;
import com.fiap.mecanica.notification.infra.persistence.repository.OsSnapshotJpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OsSnapshotRepositoryAdapter implements OsSnapshotRepositoryPort {

  private final OsSnapshotJpaRepository jpaRepository;

  @Override
  public void salvar(OsSnapshot snapshot) {
    jpaRepository.save(
        OsSnapshotEntity.builder()
            .osId(snapshot.osId())
            .osCodigo(snapshot.osCodigo())
            .clienteNome(snapshot.clienteNome())
            .clienteEmail(snapshot.clienteEmail())
            .veiculoPlaca(snapshot.veiculoPlaca())
            .veiculoMarca(snapshot.veiculoMarca())
            .veiculoModelo(snapshot.veiculoModelo())
            .veiculoAno(snapshot.veiculoAno())
            .criadoEm(LocalDateTime.now())
            .build());
  }

  @Override
  public Optional<OsSnapshot> buscarPorOsId(UUID osId) {
    return jpaRepository
        .findById(osId)
        .map(
            e ->
                new OsSnapshot(
                    e.getOsId(),
                    e.getOsCodigo(),
                    e.getClienteNome(),
                    e.getClienteEmail(),
                    e.getVeiculoPlaca(),
                    e.getVeiculoMarca(),
                    e.getVeiculoModelo(),
                    e.getVeiculoAno()));
  }
}
