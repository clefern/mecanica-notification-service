CREATE TABLE os_snapshots (
    os_id UUID PRIMARY KEY,
    os_codigo VARCHAR(50) NOT NULL,
    cliente_nome VARCHAR(255) NOT NULL,
    cliente_email VARCHAR(255) NOT NULL,
    veiculo_placa VARCHAR(10) NOT NULL,
    veiculo_marca VARCHAR(100) NOT NULL,
    veiculo_modelo VARCHAR(100) NOT NULL,
    veiculo_ano INTEGER,
    criado_em TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE processed_notifications (
    id UUID PRIMARY KEY,
    event_key VARCHAR(255) NOT NULL UNIQUE,
    processed_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_processed_notifications_event_key ON processed_notifications(event_key);
