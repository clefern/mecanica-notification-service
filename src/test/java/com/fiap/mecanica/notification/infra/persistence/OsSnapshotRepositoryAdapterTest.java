package com.fiap.mecanica.notification.infra.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.notification.infra.persistence.entity.OsSnapshotEntity;
import com.fiap.mecanica.notification.infra.persistence.repository.OsSnapshotJpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OsSnapshotRepositoryAdapterTest {

  @Mock OsSnapshotJpaRepository jpaRepository;

  @InjectMocks OsSnapshotRepositoryAdapter adapter;

  @Test
  void salvar_devePersistirEntidadeComOsDadosDoSnapshot() {
    OsSnapshot snapshot = new OsSnapshot(
        UUID.randomUUID(), "OS-001", "Maria", "maria@example.com",
        "ABC-1234", "Fiat", "Uno", 2015);

    adapter.salvar(snapshot);

    ArgumentCaptor<OsSnapshotEntity> captor = ArgumentCaptor.forClass(OsSnapshotEntity.class);
    verify(jpaRepository).save(captor.capture());
    assertThat(captor.getValue().getOsId()).isEqualTo(snapshot.osId());
    assertThat(captor.getValue().getClienteEmail()).isEqualTo(snapshot.clienteEmail());
  }

  @Test
  void buscarPorOsId_existente_deveRetornarSnapshotMapeado() {
    UUID osId = UUID.randomUUID();
    OsSnapshotEntity entity = OsSnapshotEntity.builder()
        .osId(osId).osCodigo("OS-001")
        .clienteNome("Maria").clienteEmail("maria@example.com")
        .veiculoPlaca("ABC-1234").veiculoMarca("Fiat").veiculoModelo("Uno").veiculoAno(2015)
        .criadoEm(LocalDateTime.now())
        .build();
    when(jpaRepository.findById(osId)).thenReturn(Optional.of(entity));

    Optional<OsSnapshot> result = adapter.buscarPorOsId(osId);

    assertThat(result).isPresent();
    assertThat(result.get().clienteNome()).isEqualTo("Maria");
  }

  @Test
  void buscarPorOsId_inexistente_deveRetornarVazio() {
    UUID osId = UUID.randomUUID();
    when(jpaRepository.findById(osId)).thenReturn(Optional.empty());

    assertThat(adapter.buscarPorOsId(osId)).isEmpty();
  }
}
