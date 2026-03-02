-- ============================================
-- MIGRAÇÃO V1: Criação da tabela de contas
-- ============================================
-- Flyway executa scripts em ordem (V1, V2, V3...)
-- __ (dois underlines) separa versão da descrição

CREATE TABLE IF NOT EXISTS contas (

                                      id BIGSERIAL PRIMARY KEY,

                                      descricao VARCHAR(255) NOT NULL,

    valor DECIMAL(10, 2) NOT NULL,

    data_vencimento DATE NOT NULL,

    data_pagamento DATE,

    situacao VARCHAR(50) NOT NULL DEFAULT 'PENDENTE'
    );

CREATE INDEX IF NOT EXISTS idx_contas_situacao ON contas(situacao);

CREATE INDEX IF NOT EXISTS idx_contas_data_vencimento ON contas(data_vencimento);