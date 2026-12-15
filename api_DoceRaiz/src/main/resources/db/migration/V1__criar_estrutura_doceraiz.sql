CREATE TABLE IF NOT EXISTS usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    ativo BIT NOT NULL,
    data_criacao DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS cliente (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    nome VARCHAR(120) NOT NULL,
    telefone VARCHAR(20),
    PRIMARY KEY (id),
    CONSTRAINT uk_cliente_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS categoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(80) NOT NULL,
    descricao VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT uk_categoria_nome UNIQUE (nome)
);

CREATE TABLE IF NOT EXISTS produto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    descricao VARCHAR(500),
    preco DECIMAL(10,2) NOT NULL,
    imagem VARCHAR(500),
    disponivel BIT NOT NULL,
    categoria_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_produto_categoria (categoria_id),
    CONSTRAINT fk_produto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);

CREATE TABLE IF NOT EXISTS encomenda (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cliente_id BIGINT NOT NULL,
    data_solicitacao DATETIME(6) NOT NULL,
    data_pretendida DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    observacoes VARCHAR(1000),
    valor_total DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_encomenda_cliente (cliente_id),
    INDEX idx_encomenda_status (status),
    CONSTRAINT fk_encomenda_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
);

CREATE TABLE IF NOT EXISTS item_encomenda (
    id BIGINT NOT NULL AUTO_INCREMENT,
    encomenda_id BIGINT NOT NULL,
    produto_id BIGINT NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_item_encomenda (encomenda_id),
    INDEX idx_item_produto (produto_id),
    CONSTRAINT fk_item_encomenda FOREIGN KEY (encomenda_id) REFERENCES encomenda (id),
    CONSTRAINT fk_item_produto FOREIGN KEY (produto_id) REFERENCES produto (id)
);

CREATE TABLE IF NOT EXISTS historico_encomenda (
    id BIGINT NOT NULL AUTO_INCREMENT,
    encomenda_id BIGINT NOT NULL,
    status_anterior VARCHAR(30),
    status_novo VARCHAR(30) NOT NULL,
    data_alteracao DATETIME(6) NOT NULL,
    usuario_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_historico_encomenda_data (encomenda_id, data_alteracao),
    INDEX idx_historico_usuario (usuario_id),
    CONSTRAINT fk_historico_encomenda FOREIGN KEY (encomenda_id) REFERENCES encomenda (id),
    CONSTRAINT fk_historico_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);
