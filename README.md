# Gestão de Orçamentos para Prestadores de Serviços

## Sobre o projeto

Desenvolvi o sistema para resolver um problema que encontrei ao preparar orçamentos de carpintaria. Era difícil localizar medidas, materiais e valores anotados em papel.

O sistema reúne essas informações por cliente. Um prestador de serviços pode, por exemplo, registrar as medidas de um forro ou de um piso, calcular o custo dos materiais e somar a mão de obra para chegar ao valor do orçamento.

A aplicação funciona pelo terminal e utiliza JDBC para armazenar os dados no PostgreSQL.

## Tecnologias utilizadas

- Java 21
- Maven
- JDBC
- PostgreSQL
- SQL
- Git e GitHub
- IntelliJ IDEA

## Funcionalidades

- **Clientes** — cadastrar, listar, editar e remover clientes, com validação dos dados cadastrais.
- **Orçamentos** — criar, consultar, editar e remover orçamentos vinculados a clientes.
- **Serviços e medidas** — adicionar e remover serviços e registrar suas medidas e unidades.
- **Materiais** — adicionar e remover itens, informar quantidades e preços unitários.
- **Valores** — registrar a mão de obra e calcular automaticamente o total.
- **Acompanhamento** — registrar observações e atualizar o status para rascunho, enviado, aprovado, rejeitado ou concluído.

## Documentação

- [Regras de negócio](docs/regras-de-negocio.md)

## Arquitetura e organização

O projeto está organizado em camadas, buscando separar as responsabilidades de cada parte do sistema.

- `ui` — menus e interação com o usuário.
- `domain` — entidades do sistema e cálculos do orçamento.
- `service` — validações e regras de negócio.
- `repository` — consultas e alterações de dados via JDBC.
- `database` — conexão com o PostgreSQL.

## Banco de dados

O sistema utiliza PostgreSQL para armazenamento permanente dos dados.

| Tabela | Responsabilidade |
|---|---|
| `cliente` | Dados cadastrais dos clientes |
| `orcamento` | Informações gerais dos orçamentos |
| `servico` | Serviços vinculados aos orçamentos |
| `medida` | Medidas relacionadas aos serviços |
| `material` | Informações dos materiais |
| `orcamento_material` | Relacionamento entre orçamentos e materiais, incluindo quantidades e preços unitários |

A integração com o banco de dados utiliza recursos como:

- JDBC
- PreparedStatement
- ResultSet
- Consultas SQL com JOIN
- Transações com commit e rollback
- Relacionamentos entre tabelas

## Conceitos praticados

- Programação Orientada a Objetos (POO)
- Princípio da Responsabilidade Única (SRP)
- Separação de responsabilidades
- Organização em camadas
- Regras de negócio
- Modelagem de bancos de dados relacionais
- Persistência de dados com JDBC
- Consultas SQL
- Versionamento de código com Git

## Como executar o projeto

### Pré-requisitos

- JDK 21
- Maven
- PostgreSQL
- Uma IDE Java, como IntelliJ IDEA

### Execução

1. Clone o repositório.
2. Abra o projeto na IDE.
3. Aguarde o Maven carregar as dependências.
4. Configure o banco de dados PostgreSQL.
5. Crie as tabelas necessárias para o funcionamento do sistema.
6. Configure a variável de ambiente `JDBC_PASSWORD` com a senha do PostgreSQL.
7. Execute o método `main` da classe `com.gestaoorcamentos.Main`.
8. Utilize o menu apresentado no terminal.

### Configuração da conexão

A classe `ConnectionFactory` utiliza as seguintes configurações padrão:

| Configuração | Valor |
|---|---|
| Banco de dados | gestao_orcamentos |
| Host | localhost |
| Porta | 5432 |
| Usuário | postgres |
| Senha | Variável de ambiente `JDBC_PASSWORD` |

A URL e o usuário também podem ser personalizados através das propriedades da JVM `jdbc.url` e `jdbc.usuario`.

### Como usar um banco já existente

Se os seus dados estão em `gestao_carpintaria`, você pode continuar usando esse banco. No IntelliJ IDEA, abra **Run → Edit Configurations**, selecione `com.gestaoorcamentos.Main` e adicione a opção abaixo em **VM options**. Se o campo estiver oculto, procure **Modify options → Add VM options**.

```text
-Djdbc.url=jdbc:postgresql://localhost:5432/gestao_carpintaria
```

Se preferir adotar o novo nome, faça um backup e encerre as conexões com o banco antigo. Conecte-se ao banco `postgres` como proprietário do banco antigo e, se `gestao_orcamentos` ainda não existir, execute o comando abaixo.

```sql
ALTER DATABASE gestao_carpintaria RENAME TO gestao_orcamentos;
```

A renomeação preserva as tabelas e os dados. Depois, remova a opção `-Djdbc.url` acima para usar o novo nome padrão.

## Evolução do projeto

### Implementado

- [x] Estrutura inicial do sistema
- [x] Cadastro e gerenciamento de clientes
- [x] Cadastro e gerenciamento de orçamentos
- [x] Gerenciamento de serviços, medidas e materiais
- [x] Cálculo automático dos orçamentos
- [x] Implementação de regras de negócio
- [x] Separação em camadas
- [x] Integração com PostgreSQL
- [x] Persistência de dados com JDBC
- [x] Controle de transações
- [x] Gerenciamento de status dos orçamentos

### Próximos passos

- [ ] Aprimorar o tratamento de exceções
- [ ] Melhorar a validação das entradas do usuário
- [ ] Documentar as regras de negócio
- [ ] Documentar as funcionalidades
- [ ] Implementar testes automatizados
- [ ] Aprimorar a arquitetura do sistema
- [ ] Migrar a persistência para JPA/Hibernate
- [ ] Desenvolver uma API REST com Spring Boot

## Status do projeto

Em desenvolvimento.

O projeto evolui de forma incremental conforme adquiro novos conhecimentos e identifico oportunidades de melhoria.

## Objetivo de aprendizado

Meu objetivo com este projeto é compreender como as diferentes partes de um sistema se relacionam, aprender a tomar decisões de implementação e desenvolver soluções para problemas reais.

Busco entender o motivo de cada decisão técnica e acompanhar minha evolução através do histórico de desenvolvimento do projeto.

## Autor

Lucas Gabriel Bohn
