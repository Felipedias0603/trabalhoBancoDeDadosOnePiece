-- Ativa a exclusão em cascata num banco one_piece que já existe, sem perder os dados.
-- Só é preciso rodar se o banco foi criado com uma versão antiga do 01_criar_tabelas.sql.
-- Execute como root.
USE one_piece;

ALTER TABLE visitas
    DROP FOREIGN KEY fk_visitas_piratas,
    DROP FOREIGN KEY fk_visitas_ilhas;

ALTER TABLE visitas
    ADD CONSTRAINT fk_visitas_piratas FOREIGN KEY (id_pirata)
        REFERENCES piratas (id_pirata) ON DELETE CASCADE,
    ADD CONSTRAINT fk_visitas_ilhas FOREIGN KEY (id_ilha)
        REFERENCES ilhas (id_ilha) ON DELETE CASCADE;

ALTER TABLE piratas
    DROP FOREIGN KEY fk_piratas_tripulacoes;

ALTER TABLE piratas
    ADD CONSTRAINT fk_piratas_tripulacoes FOREIGN KEY (id_tripulacao)
        REFERENCES tripulacoes (id_tripulacao) ON DELETE CASCADE;
