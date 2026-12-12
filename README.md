# One Piece: Diário de Bordo

Trabalho de Banco de Dados. Sistema de terminal em Java com MySQL que registra tripulações, piratas, ilhas e as visitas dos piratas às ilhas.

A documentação completa (requisitos, casos de uso, modelagem, dicionário de dados e consultas explicadas) está em [docs/documentacao.pdf](docs/documentacao.pdf).

## Como executar

É preciso ter Java 17 ou superior, Maven e MySQL 8.

1. No MySQL Workbench, abra e execute os scripts da pasta `sql`, nesta ordem:
   - `01_criar_tabelas.sql`: cria o banco `one_piece`. **Se ele já existir, é apagado e recriado.**
   - `02_povoar.sql`: insere os dados.
2. Copie `config.exemplo.properties` para `config.properties` e coloque o usuário e a senha do seu MySQL. Esse arquivo não vai para o GitHub.
3. Na pasta do projeto, rode:

   ```
   mvn compile exec:java
   ```

## O que o sistema faz

- Lista, insere, atualiza e exclui registros das quatro tabelas.
- Mostra 12 relatórios: 3 com junção, 3 com agrupamento, 3 com datas e 3 com subconsultas. O SQL deles também está em `sql/03_consultas.sql`.

## Organização

| Pasta | Conteúdo |
|---|---|
| `docs` | Documentação em PDF e o HTML que a gerou |
| `sql` | Criação das tabelas, povoamento e consultas |
| `src/main/java/onepiece/modelo` | Dados de cada tabela e os relatórios |
| `src/main/java/onepiece/dao` | Conexão e comandos SQL |
| `src/main/java/onepiece/visao` | Menus do terminal |

As datas das visitas são fictícias, pois a obra não usa o nosso calendário.
