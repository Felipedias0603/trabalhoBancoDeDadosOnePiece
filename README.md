One Piece: Diário de Bordo

Sistema de terminal em Java e MySQL para o registro de tripulações, piratas, ilhas e das visitas dos piratas às ilhas. Trabalho da disciplina de Banco de Dados.

Requisitos, casos de uso, modelagem, dicionário de dados e explicação das consultas estão em docs/documentacao.pdf.


Requisitos

Java 17 ou superior, Maven e MySQL 8.


Execução

1. Executar no MySQL, como root, os scripts da pasta sql na ordem:
   01_criar_tabelas.sql: cria o banco one_piece (apaga e recria caso já exista) e o usuário onepiece, com acesso restrito a esse banco e usado pelo sistema.
   02_povoar.sql: insere os dados iniciais.

2. Abrir a pasta do projeto no VS Code com a extensão Extension Pack for Java e executar com F5, ou, pelo terminal, na pasta do pom.xml:
   mvn compile exec:java

A conexão é configurada em config.properties (porta padrão 3306). A senha do root não é usada pelo sistema.


Funcionalidades

Listagem, inserção, atualização e exclusão nas quatro tabelas.

Exclusão em cascata (ON DELETE CASCADE): excluir um pirata apaga as visitas dele; excluir uma ilha apaga as visitas a ela; excluir uma tripulação apaga os piratas dela e as visitas deles.

12 relatórios: 3 com junção, 3 com agrupamento, 3 com datas e 3 com subconsultas. O SQL está em sql/03_consultas.sql.


Estrutura

docs: documentação em PDF
sql: criação das tabelas, povoamento e consultas
src/main/java/onepiece/modelo: entidades e relatórios
src/main/java/onepiece/dao: conexão e comandos SQL
src/main/java/onepiece/visao: menus do terminal

As datas das visitas são fictícias.
