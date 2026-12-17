# One Piece: Diário de Bordo

Trabalho de Banco de Dados. Sistema de terminal em Java com MySQL que registra tripulações, piratas, ilhas e as visitas dos piratas às ilhas.

A documentação completa (requisitos, casos de uso, modelagem, dicionário de dados e consultas explicadas) está em [docs/documentacao.pdf](docs/documentacao.pdf).

## Como executar

É preciso ter Java 17 ou superior, Maven e MySQL 8. **Não é preciso colocar a sua senha do MySQL no projeto.**

1. No MySQL Workbench, conectado como root, abra e execute os scripts da pasta `sql`, nesta ordem:
   - `01_criar_tabelas.sql`: cria o banco `one_piece`. **Se ele já existir, é apagado e recriado.** Também cria o usuário `onepiece`, que o sistema usa e que só acessa esse banco.
   - `02_povoar.sql`: insere os dados.
   - `04_delete_cascata.sql`: **só se** o banco foi criado com uma versão antiga do `01_criar_tabelas.sql`. Ativa a exclusão em cascata sem apagar os dados.
2. No VS Code, com a extensão "Extension Pack for Java", abra a pasta do projeto e aperte **F5**. Se preferir o terminal, rode na pasta onde está o `pom.xml`:

   ```
   mvn compile exec:java
   ```

Se o seu MySQL não estiver na porta 3306, mude a porta no `config.properties`.

## O que o sistema faz

- Lista, insere, atualiza e exclui registros das quatro tabelas. A exclusão é em cascata (`ON DELETE CASCADE`): excluir um pirata apaga as visitas dele; excluir uma ilha apaga as visitas a ela; excluir uma tripulação apaga os piratas dela e as visitas desses piratas.
- Mostra 12 relatórios: 3 com junção, 3 com agrupamento, 3 com datas e 3 com subconsultas. O SQL deles também está em `sql/03_consultas.sql`.

## Organização

| Pasta | Conteúdo |
|---|---|
| `docs` | Documentação em PDF |
| `sql` | Criação das tabelas, povoamento e consultas |
| `src/main/java/onepiece/modelo` | Dados de cada tabela e os relatórios |
| `src/main/java/onepiece/dao` | Conexão e comandos SQL |
| `src/main/java/onepiece/visao` | Menus do terminal |

As datas das visitas são fictícias, pois o anime não usa o nosso calendário.
