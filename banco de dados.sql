/* DER - Demo Day - Oullin_lógico */
CREATE DATABASE IF NOT EXISTS Oullin
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;
USE Oullin;

/* Tabelas Principais */

CREATE TABLE IF NOT EXISTS Usuario (
    id_usuario BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    sobrenome VARCHAR(255) NOT NULL,
    foto LONGBLOB NULL,
    senha TEXT NOT NULL,
    data_nascimento DATE NOT NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    telefone VARCHAR(15) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    ativo BOOLEAN NOT NULL,
    provider_id VARCHAR(100) UNIQUE,
    provedor_login ENUM('Local', 'Google', 'Facebook') NOT NULL DEFAULT 'Local',
    data_cadastro DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS Perfil_alimentar (
    id_perfil_alimentar BIGINT AUTO_INCREMENT PRIMARY KEY,
    procura_dia VARCHAR(200) NULL,
    fk_Usuario_id_usuario BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_perfil_alimentar_usuario
        FOREIGN KEY (fk_Usuario_id_usuario)
        REFERENCES Usuario (id_usuario)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Preferencia_Alimentar (
    id_preferencia_alimentar BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS Restricao_Alimentar (
    id_restricao_alimentar BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    nivel_sensibilidade ENUM('Severa_Anafixalia_Celiaca', 'Intolerância_Moderada', 'Preferência_Alimentar') NULL,
    contaminacao_cruzada BOOLEAN NULL,
    descricao TEXT
);

CREATE TABLE IF NOT EXISTS Endereco (
    id_endereco BIGINT AUTO_INCREMENT PRIMARY KEY,
    estado VARCHAR(100) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    bairro VARCHAR(100) NOT NULL,
    logradouro VARCHAR(255) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    cep VARCHAR(8) NOT NULL,
    complementos VARCHAR(255) NULL,
    apelido VARCHAR(50) NULL,
    latitude DOUBLE NULL,
    longitude DOUBLE NULL
);

CREATE TABLE IF NOT EXISTS Restaurantes (
    id_restaurante BIGINT AUTO_INCREMENT PRIMARY KEY,
    cnpj VARCHAR(14) NOT NULL UNIQUE,
    foto LONGBLOB NULL,
    nome_fantasia VARCHAR(255),
    razao_social VARCHAR(100),
    data_cadastro DATETIME NOT NULL,
    status_operacionais ENUM('ABERTO', 'FECHADO', 'PAUSADO') NOT NULL DEFAULT 'FECHADO',
    ativo BOOLEAN NOT NULL,
    aceite_termos BOOLEAN NOT NULL,
    versao_termos VARCHAR(20),
    taxa_comissao_plataforma DECIMAL(5,2) NOT NULL,
    marca VARCHAR(200),
    taxa_entrega DECIMAL(10,2) DEFAULT 0.00,
    tempo_entrega_minuto INT NULL,
    pedido_minimo DECIMAL(10,2) NULL,
    avaliacao_media DECIMAL(3,2) NULL,
    total_avaliacoes INT DEFAULT 0,
    fk_Endereco_id_endereco BIGINT NULL,
    FOREIGN KEY (fk_Endereco_id_endereco) REFERENCES Endereco(id_endereco) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS Entregador (
    id_entregador BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    sobrenome VARCHAR(200) NOT NULL,
    foto LONGBLOB NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    data_nascimento DATE NOT NULL,
    data_cadastro DATETIME NULL,
    ativo BOOLEAN NOT NULL,
    fk_Endereco_id_endereco BIGINT NOT NULL,
    FOREIGN KEY (fk_Endereco_id_endereco) REFERENCES Endereco(id_endereco) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS Pedido (
    id_pedido BIGINT AUTO_INCREMENT PRIMARY KEY,
    valor_total DECIMAL(10, 2) NOT NULL,
    status_pedido ENUM('CRIADO', 'PAGAMENTO_APROVADO', 'PREPARANDO', 'EM_ROTA', 'ENTREGUE', 'CANCELADO') NOT NULL,
    sub_total DECIMAL(10, 2) NOT NULL,
    valor_entrega DECIMAL(10, 2) NOT NULL,
    valor_desconto DECIMAL(10, 2) NOT NULL,
    criado_em DATETIME,
    pagamento_em DATETIME,
    previsao_entrega DATETIME,
    despacho_em DATETIME,
    entrega_em DATETIME,
    observacao VARCHAR(500) NULL,
    fk_Usuario_id_usuario BIGINT NOT NULL,
    fk_restaurante BIGINT NOT NULL,
    fk_Endereco_id_endereco BIGINT NULL,
    fk_Entregador_id_entregador BIGINT NULL,
    FOREIGN KEY (fk_Usuario_id_usuario) REFERENCES Usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (fk_restaurante) REFERENCES Restaurantes(id_restaurante) ON DELETE CASCADE,
    FOREIGN KEY (fk_Endereco_id_endereco) REFERENCES Endereco(id_endereco) ON DELETE SET NULL,
    FOREIGN KEY (fk_Entregador_id_entregador) REFERENCES Entregador(id_entregador) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Pagamento (
    id_pagamento BIGINT AUTO_INCREMENT PRIMARY KEY,
    valor_pago DECIMAL(10,2) NOT NULL,
    metodo_pagamento ENUM('PIX', 'CARTAO_CREDITO', 'CARTAO_DEBITO', 'CARTEIRA_DIGITAL', 'VOUCHER') NOT NULL,
    status_pagamento ENUM('PROCESSANDO', 'APROVADO', 'RECUSADO', 'ESTORNADO', 'CHARGEBACK') NOT NULL DEFAULT 'PROCESSANDO',
    codigo_autorizacao VARCHAR(50),
    transacao_gateway_id VARCHAR(100) UNIQUE,
    mensagem_retorno VARCHAR(255),
    fk_Usuario_id_usuario BIGINT NOT NULL,
    fk_Pedido_id_pedido BIGINT NULL,
    FOREIGN KEY (fk_Usuario_id_usuario) REFERENCES Usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (fk_Pedido_id_pedido) REFERENCES Pedido(id_pedido) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Notificacao (
    id_notificacao BIGINT AUTO_INCREMENT PRIMARY KEY,
    horario_envio DATETIME,
    status_notificacao ENUM('ABERTO','CANCELADO','ACEITO') NOT NULL,
    mensagem VARCHAR(255) NULL,
    lido BOOLEAN,
    fk_Restaurantes_id_restaurante BIGINT NULL,
    fk_Usuario_id_usuario BIGINT NULL,
    fk_Pedido_id_pedido BIGINT NULL,
    FOREIGN KEY (fk_Restaurantes_id_restaurante) REFERENCES Restaurantes(id_restaurante) ON DELETE CASCADE,
    FOREIGN KEY (fk_Usuario_id_usuario) REFERENCES Usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (fk_Pedido_id_pedido) REFERENCES Pedido(id_pedido) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Comentario (
    id_comentario BIGINT AUTO_INCREMENT PRIMARY KEY,
    comentario TEXT,
    curtida INT,
    desaprovado INT,
    data_envio DATETIME,
    nota INT NOT NULL,
    fk_Usuario_id_usuario BIGINT NULL,
    fk_Restaurantes_id_restaurante BIGINT NOT NULL,
    fk_Pedido_id_pedido BIGINT NULL UNIQUE,
    FOREIGN KEY (fk_Usuario_id_usuario) REFERENCES Usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (fk_Restaurantes_id_restaurante) REFERENCES Restaurantes(id_restaurante) ON DELETE CASCADE,
    FOREIGN KEY (fk_Pedido_id_pedido) REFERENCES Pedido(id_pedido) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Ingrediente (
    id_ingrediente BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS Pratos (
    id_prato BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(200),
    preco DECIMAL(10,2) NOT NULL,
    foto LONGBLOB NULL,
    tipo VARCHAR(200) NULL,
    tempo_medio_preparo_minuto INT NOT NULL,
    fk_Restaurantes_id_restaurante BIGINT NOT NULL,
    FOREIGN KEY (fk_Restaurantes_id_restaurante) REFERENCES Restaurantes(id_restaurante) ON DELETE RESTRICT
);

/* Tabelas de Utensílios e Relação Prato-Utensílio */

CREATE TABLE IF NOT EXISTS Utensilio (
    id_utensilio BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    foto LONGBLOB,
    descricao TEXT
);

CREATE TABLE IF NOT EXISTS Prato_Utensilio (
    fk_prato BIGINT,
    fk_utensilio BIGINT,
    PRIMARY KEY (fk_prato, fk_utensilio),
    FOREIGN KEY (fk_prato) REFERENCES Pratos(id_prato) ON DELETE CASCADE,
    FOREIGN KEY (fk_utensilio) REFERENCES Utensilio(id_utensilio) ON DELETE CASCADE
);

/* Tabelas Associativas / Relacionamentos N:N */

CREATE TABLE IF NOT EXISTS Ingrediente_Restricao (
    fk_ingrediente BIGINT,
    fk_restricao BIGINT,
    PRIMARY KEY (fk_ingrediente, fk_restricao),
    FOREIGN KEY (fk_ingrediente) REFERENCES Ingrediente(id_ingrediente) ON DELETE CASCADE,
    FOREIGN KEY (fk_restricao) REFERENCES Restricao_Alimentar(id_restricao_alimentar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Prato_Ingrediente (
    fk_prato BIGINT,
    fk_ingrediente BIGINT,
    PRIMARY KEY (fk_prato, fk_ingrediente),
    FOREIGN KEY (fk_prato) REFERENCES Pratos(id_prato) ON DELETE CASCADE,
    FOREIGN KEY (fk_ingrediente) REFERENCES Ingrediente(id_ingrediente) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Usuario_Restricao_Alimentar (
    fk_Usuario_id_usuario BIGINT,
    fk_Restricao_Alimentar_id_restricao_alimentar BIGINT,
    PRIMARY KEY (fk_Usuario_id_usuario, fk_Restricao_Alimentar_id_restricao_alimentar),
    FOREIGN KEY (fk_Usuario_id_usuario)
        REFERENCES Usuario(id_usuario)
        ON DELETE CASCADE,
    FOREIGN KEY (fk_Restricao_Alimentar_id_restricao_alimentar)
        REFERENCES Restricao_Alimentar(id_restricao_alimentar)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Perfil_Alimentar_Preferencia (
    fk_Perfil_Alimentar_id_perfil_alimentar BIGINT,
    fk_Preferencia_Alimentar_id_preferencia_alimentar BIGINT,
    PRIMARY KEY (fk_Perfil_Alimentar_id_perfil_alimentar, fk_Preferencia_Alimentar_id_preferencia_alimentar),
    FOREIGN KEY (fk_Perfil_Alimentar_id_perfil_alimentar) REFERENCES Perfil_alimentar(id_perfil_alimentar) ON DELETE CASCADE,
    FOREIGN KEY (fk_Preferencia_Alimentar_id_preferencia_alimentar) REFERENCES Preferencia_Alimentar(id_preferencia_alimentar) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Notificacao_Entregador (
    fk_Entregador_id_entregador BIGINT,
    fk_Notificacao_id_notificacao BIGINT,
    PRIMARY KEY (fk_Entregador_id_entregador, fk_Notificacao_id_notificacao),
    FOREIGN KEY (fk_Entregador_id_entregador) REFERENCES Entregador(id_entregador) ON DELETE RESTRICT,
    FOREIGN KEY (fk_Notificacao_id_notificacao) REFERENCES Notificacao(id_notificacao) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Pedido_Pratos (
    fk_Pratos_id_prato BIGINT,
    fk_Pedido_id_pedido BIGINT,
    quantidade INT NOT NULL DEFAULT 1,
    preco_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (fk_Pratos_id_prato, fk_Pedido_id_pedido),
    FOREIGN KEY (fk_Pratos_id_prato) REFERENCES Pratos(id_prato) ON DELETE RESTRICT,
    FOREIGN KEY (fk_Pedido_id_pedido) REFERENCES Pedido(id_pedido) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Restaurantes_Pagamento (
    fk_Restaurantes_id_restaurante BIGINT,
    fk_Pagamento_id_pagamento BIGINT,
    PRIMARY KEY (fk_Restaurantes_id_restaurante, fk_Pagamento_id_pagamento),
    FOREIGN KEY (fk_Restaurantes_id_restaurante) REFERENCES Restaurantes(id_restaurante) ON DELETE RESTRICT,
    FOREIGN KEY (fk_Pagamento_id_pagamento) REFERENCES Pagamento(id_pagamento) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Usuario_Endereco (
    fk_Usuario_id_usuario BIGINT,
    fk_Endereco_id_endereco BIGINT,
    PRIMARY KEY (fk_Usuario_id_usuario, fk_Endereco_id_endereco),
    FOREIGN KEY (fk_Usuario_id_usuario) REFERENCES Usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (fk_Endereco_id_endereco) REFERENCES Endereco(id_endereco) ON DELETE CASCADE
);
