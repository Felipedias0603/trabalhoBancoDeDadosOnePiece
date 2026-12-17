-- Cria o banco do zero. ATENÇÃO: apaga o banco one_piece, se ele já existir.
DROP DATABASE IF EXISTS one_piece;
CREATE DATABASE one_piece CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE one_piece;

CREATE TABLE tripulacoes (
    id_tripulacao INT AUTO_INCREMENT,
    nome          VARCHAR(60) NOT NULL,
    navio         VARCHAR(60) NOT NULL,
    CONSTRAINT pk_tripulacoes PRIMARY KEY (id_tripulacao),
    CONSTRAINT uk_tripulacoes_nome UNIQUE (nome)
);

CREATE TABLE piratas (
    id_pirata     INT AUTO_INCREMENT,
    nome          VARCHAR(60) NOT NULL,
    funcao        VARCHAR(40) NOT NULL,
    recompensa    BIGINT      NOT NULL DEFAULT 0,   -- em berries
    id_tripulacao INT         NOT NULL,
    CONSTRAINT pk_piratas PRIMARY KEY (id_pirata),
    CONSTRAINT uk_piratas_nome UNIQUE (nome),
    CONSTRAINT ck_piratas_recompensa CHECK (recompensa >= 0),
    -- Excluir uma tripulação exclui também os seus piratas (e as visitas deles).
    CONSTRAINT fk_piratas_tripulacoes FOREIGN KEY (id_tripulacao)
        REFERENCES tripulacoes (id_tripulacao) ON DELETE CASCADE
);

CREATE TABLE ilhas (
    id_ilha   INT AUTO_INCREMENT,
    nome      VARCHAR(60)  NOT NULL,
    mar       VARCHAR(20)  NOT NULL,
    descricao VARCHAR(120) NOT NULL,
    CONSTRAINT pk_ilhas PRIMARY KEY (id_ilha),
    CONSTRAINT uk_ilhas_nome UNIQUE (nome),
    CONSTRAINT ck_ilhas_mar CHECK (mar IN ('East Blue', 'West Blue', 'North Blue', 'South Blue',
                                           'Grand Line', 'Calm Belt', 'Novo Mundo'))
);

-- Resolve o relacionamento N:N entre piratas e ilhas.
-- data_saida nula significa que o pirata ainda está na ilha.
CREATE TABLE visitas (
    id_visita    INT AUTO_INCREMENT,
    id_pirata    INT  NOT NULL,
    id_ilha      INT  NOT NULL,
    data_chegada DATE NOT NULL,
    data_saida   DATE NULL,
    CONSTRAINT pk_visitas PRIMARY KEY (id_visita),
    CONSTRAINT uk_visitas UNIQUE (id_pirata, id_ilha, data_chegada),
    CONSTRAINT ck_visitas_datas CHECK (data_saida IS NULL OR data_saida >= data_chegada),
    -- Excluir um pirata ou uma ilha exclui também as visitas ligadas a ele.
    CONSTRAINT fk_visitas_piratas FOREIGN KEY (id_pirata)
        REFERENCES piratas (id_pirata) ON DELETE CASCADE,
    CONSTRAINT fk_visitas_ilhas FOREIGN KEY (id_ilha)
        REFERENCES ilhas (id_ilha) ON DELETE CASCADE
);

-- Usuário do sistema, para ninguém precisar colocar a senha do root no projeto.
-- Só acessa pelo próprio computador e só mexe nos dados do banco one_piece.
CREATE USER IF NOT EXISTS 'onepiece'@'localhost' IDENTIFIED BY 'onepiece123';
GRANT SELECT, INSERT, UPDATE, DELETE ON one_piece.* TO 'onepiece'@'localhost';
