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
@Table(name = "os_snapshots")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OsSnapshotEntity {

  @Id
  @Column(name = "os_id")
  private UUID osId;

  @Column(name = "os_codigo", nullable = false)
  private String osCodigo;

  @Column(name = "cliente_nome", nullable = false)
  private String clienteNome;

  @Column(name = "cliente_email", nullable = false)
  private String clienteEmail;

  @Column(name = "veiculo_placa", nullable = false)
  private String veiculoPlaca;

  @Column(name = "veiculo_marca", nullable = false)
  private String veiculoMarca;

  @Column(name = "veiculo_modelo", nullable = false)
  private String veiculoModelo;

  @Column(name = "veiculo_ano")
  private Integer veiculoAno;

  @Column(name = "criado_em", nullable = false)
  private LocalDateTime criadoEm;
}
