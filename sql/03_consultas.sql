-- As 12 consultas do trabalho. São as mesmas do menu de relatórios do sistema.
USE one_piece;

-- ===================== JUNÇÕES =====================

-- 1. Lista cada pirata com a sua tripulação e o navio dela.
SELECT p.nome AS pirata, p.funcao, t.nome AS tripulacao, t.navio
FROM piratas p
INNER JOIN tripulacoes t ON t.id_tripulacao = p.id_tripulacao
ORDER BY t.nome, p.nome;

-- 2. Mostra quem visitou cada ilha. O LEFT JOIN mantém as ilhas sem visita.
SELECT i.nome AS ilha, i.mar, p.nome AS visitante
FROM ilhas i
LEFT JOIN visitas v ON v.id_ilha = i.id_ilha
LEFT JOIN piratas p ON p.id_pirata = v.id_pirata
ORDER BY i.nome, v.data_chegada, p.nome;

-- 3. Mostra cada visita com o pirata, a tripulação dele e a ilha.
SELECT p.nome AS pirata, t.nome AS tripulacao, i.nome AS ilha, v.data_chegada, v.data_saida
FROM visitas v
INNER JOIN piratas p ON p.id_pirata = v.id_pirata
INNER JOIN tripulacoes t ON t.id_tripulacao = p.id_tripulacao
INNER JOIN ilhas i ON i.id_ilha = v.id_ilha
ORDER BY v.data_chegada, p.nome;

-- ============ GROUP BY, AGREGAÇÃO E HAVING ============

-- 4. Conta quantos piratas há em cada tripulação.
SELECT t.nome AS tripulacao, COUNT(p.id_pirata) AS total_piratas
FROM tripulacoes t
LEFT JOIN piratas p ON p.id_tripulacao = t.id_tripulacao
GROUP BY t.id_tripulacao, t.nome
ORDER BY total_piratas DESC, t.nome;

-- 5. Mostra a soma e a maior recompensa de cada tripulação. Tripulação sem piratas aparece com zero.
SELECT t.nome AS tripulacao, COALESCE(SUM(p.recompensa), 0) AS total_recompensas,
       COALESCE(MAX(p.recompensa), 0) AS maior_recompensa
FROM tripulacoes t
LEFT JOIN piratas p ON p.id_tripulacao = t.id_tripulacao
GROUP BY t.id_tripulacao, t.nome
ORDER BY total_recompensas DESC, t.nome;

-- 6. Mostra somente as ilhas que receberam mais de duas visitas.
SELECT i.nome AS ilha, COUNT(*) AS total_visitas
FROM ilhas i
INNER JOIN visitas v ON v.id_ilha = i.id_ilha
GROUP BY i.id_ilha, i.nome
HAVING COUNT(*) > 2
ORDER BY total_visitas DESC, i.nome;

-- ================= FUNÇÕES DE DATAS =================

-- 7. Lista as chegadas de um mês e ano (no sistema, o usuário informa os dois).
SELECT p.nome AS pirata, i.nome AS ilha, v.data_chegada
FROM visitas v
INNER JOIN piratas p ON p.id_pirata = v.id_pirata
INNER JOIN ilhas i ON i.id_ilha = v.id_ilha
WHERE MONTH(v.data_chegada) = 7 AND YEAR(v.data_chegada) = 2024
ORDER BY v.data_chegada, p.nome;

-- 8. Calcula os dias de cada visita (saída menos chegada). Se o pirata ainda não saiu, conta até hoje.
SELECT p.nome AS pirata, i.nome AS ilha, v.data_chegada,
       DATEDIFF(COALESCE(v.data_saida, CURDATE()), v.data_chegada) AS dias,
       IF(v.data_saida IS NULL, 'Ainda na ilha', 'Encerrada') AS situacao
FROM visitas v
INNER JOIN piratas p ON p.id_pirata = v.id_pirata
INNER JOIN ilhas i ON i.id_ilha = v.id_ilha
ORDER BY dias DESC, p.nome;

-- 9. Conta quantas chegadas aconteceram em cada mês e ano.
SELECT YEAR(data_chegada) AS ano, MONTH(data_chegada) AS mes, COUNT(*) AS total_chegadas
FROM visitas
GROUP BY YEAR(data_chegada), MONTH(data_chegada)
ORDER BY ano, mes;

-- ================ CONSULTAS ANINHADAS ================

-- 10. Mostra os piratas com recompensa acima da média de todos os piratas.
SELECT nome AS pirata, recompensa
FROM piratas
WHERE recompensa > (SELECT AVG(recompensa) FROM piratas)
ORDER BY recompensa DESC, nome;

-- 11. Mostra as ilhas que nunca foram visitadas.
SELECT i.nome AS ilha, i.mar, i.descricao
FROM ilhas i
WHERE NOT EXISTS (SELECT 1 FROM visitas v WHERE v.id_ilha = i.id_ilha)
ORDER BY i.nome;

-- 12. Mostra as tripulações com mais membros que a média por tripulação.
SELECT t.nome AS tripulacao, COUNT(p.id_pirata) AS total_piratas
FROM tripulacoes t
INNER JOIN piratas p ON p.id_tripulacao = t.id_tripulacao
GROUP BY t.id_tripulacao, t.nome
HAVING COUNT(p.id_pirata) > (
    SELECT AVG(q.total)
    FROM (SELECT COUNT(p2.id_pirata) AS total
          FROM tripulacoes t2
          LEFT JOIN piratas p2 ON p2.id_tripulacao = t2.id_tripulacao
          GROUP BY t2.id_tripulacao) AS q
)
ORDER BY total_piratas DESC, t.nome;
