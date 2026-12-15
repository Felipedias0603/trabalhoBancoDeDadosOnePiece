package onepiece.modelo;

/**
 * As 12 consultas do trabalho, iguais às do arquivo sql/03_consultas.sql.
 * A única diferença é a 7: aqui o mês e o ano são parâmetros (?), lá são valores de exemplo.
 */
public enum Relatorio {

    PIRATAS_E_TRIPULACOES("Junção", "Piratas e suas tripulações",
            "Lista cada pirata com a sua tripulação e o navio dela.", """
            SELECT p.nome AS pirata, p.funcao, t.nome AS tripulacao, t.navio
            FROM piratas p
            INNER JOIN tripulacoes t ON t.id_tripulacao = p.id_tripulacao
            ORDER BY t.nome, p.nome
            """),

    VISITANTES_POR_ILHA("Junção", "Quem visitou cada ilha",
            "Mostra quem visitou cada ilha. O LEFT JOIN mantém as ilhas sem visita.", """
            SELECT i.nome AS ilha, i.mar, p.nome AS visitante
            FROM ilhas i
            LEFT JOIN visitas v ON v.id_ilha = i.id_ilha
            LEFT JOIN piratas p ON p.id_pirata = v.id_pirata
            ORDER BY i.nome, v.data_chegada, p.nome
            """),

    VISITAS_COMPLETAS("Junção", "Visitas com pirata, tripulação e ilha",
            "Mostra cada visita com o pirata, a tripulação dele e a ilha.", """
            SELECT p.nome AS pirata, t.nome AS tripulacao, i.nome AS ilha, v.data_chegada, v.data_saida
            FROM visitas v
            INNER JOIN piratas p ON p.id_pirata = v.id_pirata
            INNER JOIN tripulacoes t ON t.id_tripulacao = p.id_tripulacao
            INNER JOIN ilhas i ON i.id_ilha = v.id_ilha
            ORDER BY v.data_chegada, p.nome
            """),

    PIRATAS_POR_TRIPULACAO("Agrupamento", "Total de piratas por tripulação",
            "Conta quantos piratas há em cada tripulação.", """
            SELECT t.nome AS tripulacao, COUNT(p.id_pirata) AS total_piratas
            FROM tripulacoes t
            LEFT JOIN piratas p ON p.id_tripulacao = t.id_tripulacao
            GROUP BY t.id_tripulacao, t.nome
            ORDER BY total_piratas DESC, t.nome
            """),

    RECOMPENSA_POR_TRIPULACAO("Agrupamento", "Recompensas por tripulação",
            "Mostra a soma e a maior recompensa de cada tripulação. Tripulação sem piratas aparece com zero.", """
            SELECT t.nome AS tripulacao, COALESCE(SUM(p.recompensa), 0) AS total_recompensas,
                   COALESCE(MAX(p.recompensa), 0) AS maior_recompensa
            FROM tripulacoes t
            LEFT JOIN piratas p ON p.id_tripulacao = t.id_tripulacao
            GROUP BY t.id_tripulacao, t.nome
            ORDER BY total_recompensas DESC, t.nome
            """),

    ILHAS_MAIS_VISITADAS("Agrupamento", "Ilhas com mais de duas visitas",
            "Mostra somente as ilhas que receberam mais de duas visitas.", """
            SELECT i.nome AS ilha, COUNT(*) AS total_visitas
            FROM ilhas i
            INNER JOIN visitas v ON v.id_ilha = i.id_ilha
            GROUP BY i.id_ilha, i.nome
            HAVING COUNT(*) > 2
            ORDER BY total_visitas DESC, i.nome
            """),

    CHEGADAS_NO_MES("Datas", "Chegadas em um mês e ano",
            "Lista as chegadas do mês e ano informados.", """
            SELECT p.nome AS pirata, i.nome AS ilha, v.data_chegada
            FROM visitas v
            INNER JOIN piratas p ON p.id_pirata = v.id_pirata
            INNER JOIN ilhas i ON i.id_ilha = v.id_ilha
            WHERE MONTH(v.data_chegada) = ? AND YEAR(v.data_chegada) = ?
            ORDER BY v.data_chegada, p.nome
            """),

    DIAS_DE_PERMANENCIA("Datas", "Dias de permanência em cada ilha",
            "Calcula os dias de cada visita (saída menos chegada). Se o pirata ainda não saiu, conta até hoje.", """
            SELECT p.nome AS pirata, i.nome AS ilha, v.data_chegada,
                   DATEDIFF(COALESCE(v.data_saida, CURDATE()), v.data_chegada) AS dias,
                   IF(v.data_saida IS NULL, 'Ainda na ilha', 'Encerrada') AS situacao
            FROM visitas v
            INNER JOIN piratas p ON p.id_pirata = v.id_pirata
            INNER JOIN ilhas i ON i.id_ilha = v.id_ilha
            ORDER BY dias DESC, p.nome
            """),

    CHEGADAS_POR_MES("Datas", "Total de chegadas por mês e ano",
            "Conta quantas chegadas aconteceram em cada mês e ano.", """
            SELECT YEAR(data_chegada) AS ano, MONTH(data_chegada) AS mes, COUNT(*) AS total_chegadas
            FROM visitas
            GROUP BY YEAR(data_chegada), MONTH(data_chegada)
            ORDER BY ano, mes
            """),

    RECOMPENSA_ACIMA_DA_MEDIA("Subconsulta", "Piratas com recompensa acima da média",
            "Mostra os piratas com recompensa acima da média de todos os piratas.", """
            SELECT nome AS pirata, recompensa
            FROM piratas
            WHERE recompensa > (SELECT AVG(recompensa) FROM piratas)
            ORDER BY recompensa DESC, nome
            """),

    ILHAS_NUNCA_VISITADAS("Subconsulta", "Ilhas nunca visitadas",
            "Mostra as ilhas que nunca foram visitadas.", """
            SELECT i.nome AS ilha, i.mar, i.descricao
            FROM ilhas i
            WHERE NOT EXISTS (SELECT 1 FROM visitas v WHERE v.id_ilha = i.id_ilha)
            ORDER BY i.nome
            """),

    TRIPULACOES_ACIMA_DA_MEDIA("Subconsulta", "Tripulações com mais membros que a média",
            "Mostra as tripulações com mais membros que a média por tripulação.", """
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
            ORDER BY total_piratas DESC, t.nome
            """);

    private final String categoria;
    private final String titulo;
    private final String descricao;
    private final String sql;

    Relatorio(String categoria, String titulo, String descricao, String sql) {
        this.categoria = categoria;
        this.titulo = titulo;
        this.descricao = descricao;
        this.sql = sql;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getSql() {
        return sql;
    }
}
