-- ============================================
-- MIGRAÇÃO V1: Criação da tabela de contas
-- ============================================
-- Flyway executa scripts em ordem (V1, V2, V3...)
-- __ (dois underlines) separa versão da descrição

CREATE TABLE IF NOT EXISTS contas (
    -- ID: Identificador único (auto-incremento)
                                      id BIGSERIAL PRIMARY KEY,

    -- DESCRIÇÃO: Nome da conta (obrigatório)
                                      descricao VARCHAR(255) NOT NULL,

    -- VALOR: Valor monetário (precisão exata)
    valor DECIMAL(10, 2) NOT NULL,

    -- DATA_VENCIMENTO: Data limite de pagamento
    data_vencimento DATE NOT NULL,

    -- DATA_PAGAMENTO: Data efetiva do pagamento (opcional)
    data_pagamento DATE,

    -- SITUACAO: Status da conta (PENDENTE, PAGO, ATRASADO)
    situacao VARCHAR(50) NOT NULL DEFAULT 'PENDENTE'
    );

-- Índice para melhorar performance em buscas por situação
CREATE INDEX IF NOT EXISTS idx_contas_situacao ON contas(situacao);

-- Índice para melhorar performance em buscas por data
CREATE INDEX IF NOT EXISTS idx_contas_data_vencimento ON contas(data_vencimento);