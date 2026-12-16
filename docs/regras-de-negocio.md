# Regras de negócio da gestão de orçamentos para carpintaria

Este documento descreve o que acontece ao cadastrar, consultar, editar e excluir dados pelo terminal. Cada regra indica onde o sistema aplica o comportamento e, quando há diferenças, quais operações são afetadas.

## Índice

- [Clientes](#clientes)
- [Orçamentos](#orçamentos)
- [Serviços](#serviços)
- [Medidas](#medidas)
- [Materiais](#materiais)
- [Cálculos financeiros](#cálculos-financeiros)
- [Status do orçamento](#status-do-orçamento)
- [Exclusão de orçamentos](#exclusão-de-orçamentos)

As referências seguem o fluxo de [Main.java](../src/main/java/com/gestaocarpintaria/Main.java#L17-L30) até os menus acionados por [MenuPrincipal.java](../src/main/java/com/gestaocarpintaria/ui/MenuPrincipal.java#L30-L89). As validações do terminal não se estendem automaticamente a chamadas diretas aos construtores ou repositórios.

As notas de **SQL local** descrevem a cópia do esquema em `target/verificacao/esquema-original.sql`, ignorada pelo Git. Elas não confirmam o esquema de uma instalação em uso. Os links apontam para o código versionado, incluindo as instruções SQL executadas via JDBC.

## Clientes

### RN001 — Obrigatoriedade do nome do cliente

**Descrição**

No cadastro e na edição, o menu pede o nome novamente se a entrada estiver vazia ou contiver apenas espaços em branco.

**Objetivo**

Permitir que o profissional identifique o cliente ao escolher o destinatário de um orçamento.

**Implementação**

- Classe [ClienteMenu.java](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java)
- Métodos [`cadastrarCliente()`](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java#L22-L28) e [`editarCliente()`](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java#L142-L147)
- Classe [ClienteService.java](../src/main/java/com/gestaocarpintaria/service/ClienteService.java)
- Método [`validarNome()`](../src/main/java/com/gestaocarpintaria/service/ClienteService.java#L14-L20)
- SQL local — A coluna `cliente.nome` é `varchar(100) NOT NULL`. A verificação de texto em branco ocorre no menu por meio do serviço.

---

### RN002 — Telefone obrigatório com 11 dígitos

**Descrição**

No cadastro e na edição, o telefone deve conter exatamente 11 dígitos de 0 a 9. Espaços, parênteses e hífens impedem a aceitação da entrada.

**Objetivo**

Manter os telefones em um formato uniforme para o contato com os clientes.

**Implementação**

- Classe [ClienteMenu.java](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java)
- Métodos [`cadastrarCliente()`](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java#L30-L35) e [`editarCliente()`](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java#L149-L154)
- Classe [ClienteService.java](../src/main/java/com/gestaocarpintaria/service/ClienteService.java)
- Método [`validarTelefone()`](../src/main/java/com/gestaocarpintaria/service/ClienteService.java#L22-L27)
- SQL local — `cliente.numero_telefone` é `varchar(11) NOT NULL`. O serviço confere os dígitos e o comprimento exato.

---

### RN003 — E-mail opcional

**Descrição**

O cliente pode ser cadastrado com o e-mail em branco. Na edição, pressionar Enter sem digitar um endereço substitui o valor anterior por texto vazio. O menu não verifica o formato do endereço.

**Objetivo**

Permitir o cadastro e a atualização dos contatos de clientes que usam apenas o telefone.

**Implementação**

- Classe [ClienteMenu.java](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java)
- Métodos [`cadastrarCliente()`](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java#L37-L43) e [`editarCliente()`](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java#L156-L159)
- Classe [ClienteRepository.java](../src/main/java/com/gestaocarpintaria/repository/ClienteRepository.java)
- Métodos [`Cadastrar()`](../src/main/java/com/gestaocarpintaria/repository/ClienteRepository.java#L33-L51) e [`editar()`](../src/main/java/com/gestaocarpintaria/repository/ClienteRepository.java#L66-L80)
- SQL local — `cliente.email` é `varchar(100)` e admite `NULL`. O menu envia o texto digitado, inclusive quando vazio.

---

### RN004 — Vários orçamentos por cliente

**Descrição**

Um cliente já vinculado a um orçamento continua disponível para novos orçamentos. A consulta apresenta cada orçamento separadamente.

**Objetivo**

Manter propostas distintas para diferentes trabalhos ou pedidos do mesmo cliente.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L33-L64) e [`listarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L156-L164)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L68-L88) e [`findAll()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L111-L128)
- SQL local — A coluna `orcamento.cliente_id` não tem restrição de unicidade.

---

### RN005 — Restrição de exclusão de clientes

**Descrição**

O menu bloqueia a exclusão quando encontra pelo menos um orçamento do cliente, independentemente do status. Só solicita a exclusão de um cliente encontrado e sem vínculos.

**Objetivo**

Preservar a identificação do cliente em todas as propostas, inclusive nas já concluídas ou rejeitadas.

**Implementação**

- Classe [ClienteMenu.java](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java)
- Método [`removerCliente()`](../src/main/java/com/gestaocarpintaria/ui/ClienteMenu.java#L87-L107)
- Classe [ClienteService.java](../src/main/java/com/gestaocarpintaria/service/ClienteService.java)
- Método [`clientePossuiOrcamento()`](../src/main/java/com/gestaocarpintaria/service/ClienteService.java#L29-L32)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`existeOrcamentoCliente()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L19-L35)
- Classe [ClienteRepository.java](../src/main/java/com/gestaocarpintaria/repository/ClienteRepository.java)
- Método [`remover()`](../src/main/java/com/gestaocarpintaria/repository/ClienteRepository.java#L53-L64)
- SQL local — A chave estrangeira `orcamento_cliente_id_fkey` referencia `cliente(id)` sem exclusão em cascata.

---

### RN030 — Nome atualizado nas propostas existentes

**Descrição**

Ao consultar novamente um orçamento depois de renomear o cliente, o menu exibe o nome atualizado. A consulta obtém o nome do cadastro atual pelo identificador do cliente.

**Objetivo**

Manter a identificação do cliente consistente em todas as propostas após uma correção cadastral.

**Implementação**

- Classe [ClienteRepository.java](../src/main/java/com/gestaocarpintaria/repository/ClienteRepository.java)
- Método [`editar()`](../src/main/java/com/gestaocarpintaria/repository/ClienteRepository.java#L66-L80)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`findAll()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L111-L126)
- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`listarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L156-L173)

## Orçamentos

### RN006 — Vínculo obrigatório com um cliente cadastrado

**Descrição**

Para iniciar um orçamento, é preciso selecionar o identificador de um cliente da lista. Se a lista estiver vazia ou o identificador não for encontrado, o cadastro não prossegue.

**Objetivo**

Associar cada proposta a um destinatário já identificado pela carpintaria.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L33-L64)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Construtor [`Orcamento(Cliente, String)`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L17-L24)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L68-L88)
- SQL local — `orcamento.cliente_id` é `NOT NULL` e a chave `orcamento_cliente_id_fkey` exige um cliente existente.

---

### RN007 — Serviço inicial do orçamento

**Descrição**

O cadastro pelo terminal inclui exatamente um serviço antes de salvar o orçamento. É possível acrescentar outros na edição. O repositório percorre a lista recebida sem verificar se está vazia.

**Objetivo**

Registrar desde a primeira gravação qual trabalho está sendo orçado.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L64-L77)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`adicionarServico()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L95-L97)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`cadastrarCompleto()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L37-L57)

---

### RN008 — Material inicial do orçamento

**Descrição**

O cadastro pelo terminal inclui pelo menos um material. Só depois do primeiro item o usuário pode encerrar a inclusão. O repositório grava os itens recebidos sem exigir uma quantidade mínima de vínculos.

**Objetivo**

Incluir na proposta os insumos previstos para a execução do trabalho.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L107-L146)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`adicionarOrcamentoMaterial()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L103-L105)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`cadastrarCompleto()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L37-L57)

---

### RN009 — Data de criação automática

**Descrição**

Ao criar um orçamento pelo terminal, o sistema usa a data local daquele dia. Ao consultar um orçamento já salvo, recupera a data original. As opções de edição preservam essa data.

**Objetivo**

Permitir que o profissional identifique quando preparou a proposta, mesmo após revisões.

**Implementação**

- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Construtores [`Orcamento(Cliente, String)`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L17-L24) e [`Orcamento(long, Cliente, String, BigDecimal, StatusOrcamento, LocalDate)`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L26-L32)
- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L61-L64) e [`listarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L207-L208)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L68-L88) e [`findAll()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L111-L125)
- SQL local — `orcamento.data_criacao` é `date NOT NULL`. A aplicação fornece a data.

---

### RN010 — Status inicial de rascunho

**Descrição**

O orçamento criado pelo terminal começa em `RASCUNHO`. Ao abrir uma proposta existente, o sistema recupera o status gravado.

**Objetivo**

Distinguir uma proposta recém-criada das que já tiveram o andamento atualizado.

**Implementação**

- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Construtores [`Orcamento(Cliente, String)`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L17-L24) e [`Orcamento(long, Cliente, String, BigDecimal, StatusOrcamento, LocalDate)`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L26-L32)
- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L61-L64)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L68-L88) e [`findAll()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L111-L125)

---

### RN011 — Validação da mão de obra na edição

**Descrição**

Na edição, o menu rejeita valores negativos e aceita zero. No cadastro inicial, envia o valor digitado para gravação sem verificar o sinal. Se uma mão de obra negativa for gravada, ela reduz o total.

**Objetivo**

Evitar que a alteração do custo do trabalho gere uma dedução indevida no preço da proposta.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L141-L146), [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L490-L497) e [`lerValorMaoDeObra()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L575-L584)
- Classe [OrcamentoService.java](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java)
- Método [`validarMaoDeObra()`](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java#L37-L42)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Métodos [`setValorMaoDeObra()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L67-L69) e [`calculaValorTotal()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L34-L41)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L68-L88) e [`atualizarValorMaoDeObra()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L279-L292)
- SQL local — `orcamento.valor_mao_de_obra` é `numeric(10,2) DEFAULT 0.00 NOT NULL`, sem `CHECK` de sinal.

---

### RN031 — Observação opcional e substituível

**Descrição**

O usuário pode deixar a observação em branco no cadastro. Na edição, o novo texto substitui o anterior, inclusive quando a entrada está vazia. A atualização afeta apenas a observação do orçamento escolhido.

**Objetivo**

Registrar ou retirar informações complementares do pedido sem alterar os itens e os preços.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L61-L64) e [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L480-L487)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`setObservacao()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L75-L77)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L68-L88) e [`atualizarObservacao()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L294-L304)
- SQL local — `orcamento.observacao` é `text NOT NULL` e aceita texto vazio.

## Serviços

### RN012 — Vários serviços no mesmo orçamento

**Descrição**

A edição permite acrescentar serviços ao orçamento. A consulta apresenta cada serviço com as medidas cadastradas para ele.

**Objetivo**

Reunir trabalhos como a instalação de uma porta e a montagem de um armário na mesma proposta.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L288-L305) e [`listarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L175-L192)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`adicionarServico()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L95-L97)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarServicoCompleto()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L192-L206) e [`cadastraServico()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L90-L109)
- Classe [ServicoRepository.java](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java)
- Método [`buscarPorOrcamento()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L13-L30)
- SQL local — `servico.orcamento_id` é `NOT NULL`. A chave `servico_orcamento_id_fkey` referencia `orcamento(id)` e permite vários serviços por orçamento.

---

### RN013 — Proteção do último serviço

**Descrição**

Na edição, o sistema só remove um serviço se o orçamento tiver mais de um. A contagem é feita antes de solicitar a exclusão ao repositório.

**Objetivo**

Evitar que a retirada de um trabalho deixe a proposta sem nenhum serviço.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L307-L327)
- Classe [OrcamentoService.java](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java)
- Método [`removerServico()`](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java#L19-L26)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Métodos [`quantidadeServico()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L43-L45) e [`removerServico()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L47-L49)

---

### RN014 — Medidas exigidas apenas para o serviço inicial

**Descrição**

O primeiro serviço exige pelo menos uma medida durante o cadastro do orçamento. Na edição, é possível gravar um novo serviço sem medidas. O método `cadastrarMedida()` não coleta dados nessa etapa. O usuário pode acrescentar as medidas depois.

**Objetivo**

Registrar as dimensões do primeiro trabalho já na elaboração da proposta.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L79-L105), [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L288-L305) e [`cadastrarMedida()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L571-L573)
- Classe [Servico.java](../src/main/java/com/gestaocarpintaria/domain/Servico.java)
- Construtor [`Servico(String, String)`](../src/main/java/com/gestaocarpintaria/domain/Servico.java#L11-L15)
- Método [`adicionarMedida()`](../src/main/java/com/gestaocarpintaria/domain/Servico.java#L41-L43)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`cadastrarServicoCompleto()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L192-L206)

---

### RN032 — Exclusão das medidas junto com o serviço

**Descrição**

Quando a RN013 permite a remoção, o sistema exclui todas as medidas do serviço selecionado e depois o próprio serviço. Se a operação falhar, o repositório desfaz as exclusões da transação.

**Objetivo**

Evitar medidas sem o trabalho correspondente e preservar as dimensões dos demais serviços.

**Implementação**

- Classe [OrcamentoService.java](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java)
- Método [`removerServico()`](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java#L19-L26)
- Classe [ServicoRepository.java](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java)
- Método [`removerServico()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L64-L86)
- SQL local — A chave `medida_servico_id_fkey` referencia `servico(id)`. O repositório exclui explicitamente as medidas por `servico_id`.

## Medidas

### RN015 — Várias medidas por serviço

**Descrição**

É possível informar várias medidas para o primeiro serviço durante o cadastro do orçamento. Na edição, o usuário pode escolher um serviço e acrescentar uma medida por vez.

**Objetivo**

Registrar dimensões complementares, como altura, largura e profundidade, para a mesma peça.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L79-L105) e [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L339-L380)
- Classe [Servico.java](../src/main/java/com/gestaocarpintaria/domain/Servico.java)
- Método [`adicionarMedida()`](../src/main/java/com/gestaocarpintaria/domain/Servico.java#L41-L43)
- Classe [ServicoRepository.java](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java)
- Métodos [`adicionarMedida()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L47-L51), [`cadastraMedida()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L88-L107) e [`buscarMedidas()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L32-L45)
- SQL local — `medida.servico_id` é `NOT NULL`. A chave `medida_servico_id_fkey` permite várias medidas para o mesmo serviço.

---

### RN016 — Proteção da última medida

**Descrição**

Ao editar um serviço, o usuário só pode remover uma medida individualmente se houver mais de uma. Essa verificação ocorre na remoção e não impede o cadastro de um serviço adicional sem medidas.

**Objetivo**

Preservar ao menos uma dimensão de referência quando o usuário remove medidas de um serviço que continua no orçamento.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L382-L401)
- Classe [ServicoService.java](../src/main/java/com/gestaocarpintaria/service/ServicoService.java)
- Método [`removerMedida()`](../src/main/java/com/gestaocarpintaria/service/ServicoService.java#L15-L22)
- Classe [Servico.java](../src/main/java/com/gestaocarpintaria/domain/Servico.java)
- Métodos [`quantidadeMedidas()`](../src/main/java/com/gestaocarpintaria/domain/Servico.java#L17-L19) e [`removerMedida()`](../src/main/java/com/gestaocarpintaria/domain/Servico.java#L21-L23)
- Classe [ServicoRepository.java](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java)
- Método [`removerMedida()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L53-L62)

---

### RN017 — Validação do tamanho da medida

**Descrição**

No cadastro e na inclusão de medidas pela edição, o menu rejeita zero e valores negativos. A verificação usa apenas `tamanhoMedida <= 0`, por isso `NaN` e infinito positivo passam pela validação em Java.

**Objetivo**

Evitar que medidas de tamanho zero ou negativo sejam usadas como dimensões de uma peça.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L82-L93), [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L363-L377) e [`lerTamanhoMedida()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L608-L617)
- Classe [ServicoService.java](../src/main/java/com/gestaocarpintaria/service/ServicoService.java)
- Método [`validarTamanhoMedida()`](../src/main/java/com/gestaocarpintaria/service/ServicoService.java#L24-L29)
- Classe [ServicoRepository.java](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java)
- Método [`cadastraMedida()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L88-L107)
- SQL local — `medida.valor` é `numeric(10,2) NOT NULL`, sem `CHECK` de positividade. A validação ocorre antes da gravação.

---

### RN033 — Unidade própria de cada medida

**Descrição**

Cada medida guarda e exibe a unidade digitada. Um serviço pode ter, por exemplo, a altura em metros e a largura em centímetros. A consulta mantém as unidades informadas sem converter os valores.

**Objetivo**

Permitir a leitura de cada dimensão na unidade usada no levantamento das medidas.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L82-L93), [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L363-L377) e [`listarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L183-L191)
- Classe [Medida.java](../src/main/java/com/gestaocarpintaria/domain/Medida.java)
- Construtor [`Medida(String, double, String)`](../src/main/java/com/gestaocarpintaria/domain/Medida.java#L9-L13)
- Método [`getUnidadeMedida()`](../src/main/java/com/gestaocarpintaria/domain/Medida.java#L19-L21)
- Classe [ServicoRepository.java](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java)
- Métodos [`cadastraMedida()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L88-L107) e [`buscarMedidas()`](../src/main/java/com/gestaocarpintaria/repository/ServicoRepository.java#L32-L45)
- SQL local — `medida.unidade_medida` é `varchar(30) NOT NULL`. O menu recebe texto livre.

## Materiais

### RN018 — Vários materiais no mesmo orçamento

**Descrição**

O usuário pode incluir vários itens durante o cadastro e acrescentar outros ao editar a proposta. A consulta reúne todos os itens vinculados ao orçamento selecionado.

**Objetivo**

Compor a lista de insumos necessários para executar o conjunto de serviços orçados.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L107-L139) e [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L422-L445)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`adicionarOrcamentoMaterial()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L103-L105)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarCompleto()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L49-L57), [`adicionarMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L208-L227) e [`buscarMateriais()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L139-L156)
- SQL local — A chave `orcamento_material_orcamento_id_fkey` vincula cada item a um orçamento por `orcamento_id`.

---

### RN019 — Proteção do último material

**Descrição**

Na edição, o sistema só permite retirar um item se houver mais de um vínculo de material no orçamento. A contagem considera os itens da lista, mesmo quando seus nomes se repetem.

**Objetivo**

Manter ao menos um insumo na proposta depois de uma exclusão individual.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L447-L467)
- Classe [OrcamentoService.java](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java)
- Método [`removerMaterial()`](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java#L28-L35)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Métodos [`quantidadeMaterial()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L51-L53) e [`removerMaterial()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L55-L57)

---

### RN020 — Quantidade positiva de material

**Descrição**

Na inclusão de materiais, tanto no cadastro quanto na edição, o menu exige uma quantidade maior que zero. Aceita frações positivas e repete a solicitação para zero ou valores negativos.

**Objetivo**

Usar uma quantidade efetiva de insumo no cálculo de cada item.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L118-L126), [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L431-L442) e [`lerQuantidadeMaterial()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L586-L595)
- Classe [OrcamentoService.java](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java)
- Método [`validarQuantidadeMaterial()`](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java#L44-L49)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`cadastrarOrcamentoMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L258-L277)
- SQL local — `orcamento_material.quantidade` é `numeric(10,2) NOT NULL`, sem `CHECK` de positividade. A validação em Java considera o valor digitado, sem limitar as casas decimais.

---

### RN021 — Preço unitário igual ou superior a zero

**Descrição**

No cadastro e na inclusão pela edição, o menu rejeita preços unitários negativos e aceita zero. Um item com preço zero permanece na lista com subtotal zero.

**Objetivo**

Permitir o registro de insumos sem custo e evitar que um preço negativo reduza o custo dos materiais.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L121-L126), [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L435-L442) e [`lerPrecoUnitario()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L597-L606)
- Classe [OrcamentoService.java](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java)
- Método [`validarPrecoUnitario()`](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java#L51-L56)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`cadastrarOrcamentoMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L258-L277)
- SQL local — `orcamento_material.preco_unitario` é `numeric(10,2) NOT NULL`, sem `CHECK` de sinal.

---

### RN022 — Reutilização de um material entre orçamentos

**Descrição**

Quando recebe um material com identificador, o repositório pode vinculá-lo a outro orçamento sem cadastrá-lo de novo. O terminal sempre cria um material sem identificador, tanto no cadastro quanto na edição. Digitar o mesmo nome e a mesma unidade gera um novo cadastro.

**Objetivo**

Permitir que propostas diferentes façam referência ao mesmo insumo quando o cadastro existente é fornecido ao repositório.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L110-L126) e [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L422-L442)
- Classe [Material.java](../src/main/java/com/gestaocarpintaria/domain/Material.java)
- Construtor [`Material(String, String)`](../src/main/java/com/gestaocarpintaria/domain/Material.java#L8-L11)
- Método [`getId()`](../src/main/java/com/gestaocarpintaria/domain/Material.java#L21-L23)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarCompleto()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L49-L56), [`adicionarMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L208-L227), [`cadastrarMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L240-L256) e [`cadastrarOrcamentoMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L258-L277)
- SQL local — A chave `orcamento_material_material_id_fkey` referencia `material(id)` e permite que o mesmo `material_id` apareça em diferentes orçamentos.

---

### RN023 — Quantidade e preço por vínculo

**Descrição**

O cadastro de material contém o nome e a unidade. Cada vínculo `OrcamentoMaterial` registra a quantidade e o preço unitário usados naquela proposta. A consulta recupera esses valores do próprio vínculo.

**Objetivo**

Permitir que o custo e a quantidade de um insumo variem de uma proposta para outra.

**Implementação**

- Classe [Material.java](../src/main/java/com/gestaocarpintaria/domain/Material.java)
- Construtor [`Material(String, String)`](../src/main/java/com/gestaocarpintaria/domain/Material.java#L8-L11)
- Classe [OrcamentoMaterial.java](../src/main/java/com/gestaocarpintaria/domain/OrcamentoMaterial.java)
- Construtor [`OrcamentoMaterial(Material, BigDecimal, BigDecimal)`](../src/main/java/com/gestaocarpintaria/domain/OrcamentoMaterial.java#L11-L15)
- Métodos [`getQuantidade()`](../src/main/java/com/gestaocarpintaria/domain/OrcamentoMaterial.java#L21-L23) e [`getPrecoUnitario()`](../src/main/java/com/gestaocarpintaria/domain/OrcamentoMaterial.java#L25-L27)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`cadastrarMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L240-L256), [`cadastrarOrcamentoMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L258-L277) e [`buscarMateriais()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L139-L156)
- SQL local — Em `orcamento_material`, `material_id`, `orcamento_id`, `quantidade` e `preco_unitario` são `NOT NULL`.

---

### RN024 — Remoção isolada de um material

**Descrição**

A remoção individual exclui apenas o vínculo escolhido, pelo identificador do item. O cadastro do material e os demais vínculos, inclusive os de outros orçamentos, permanecem intactos.

**Objetivo**

Permitir a revisão dos insumos de uma proposta sem mudar a composição das demais.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L447-L467)
- Classe [OrcamentoService.java](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java)
- Método [`removerMaterial()`](../src/main/java/com/gestaocarpintaria/service/OrcamentoService.java#L28-L35)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`removerMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L229-L238)
- SQL local — `orcamento_material_pkey` identifica cada vínculo por `id`. A exclusão usa `DELETE FROM orcamento_material WHERE id = ?`.

---

### RN034 — Itens repetidos no mesmo orçamento

**Descrição**

Duas inclusões com o mesmo nome e unidade permanecem em linhas separadas, cada uma com sua quantidade e preço. Se o repositório receber o mesmo identificador de material mais de uma vez, também cria vínculos distintos. Todos entram na soma.

**Objetivo**

Representar separadamente parcelas do mesmo insumo com quantidades ou preços diferentes.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`cadastrarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L107-L139) e [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L422-L442)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`adicionarMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L208-L227), [`cadastrarOrcamentoMaterial()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L258-L277) e [`buscarMateriais()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L139-L156)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Métodos [`adicionarOrcamentoMaterial()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L103-L105) e [`calculaValorTotal()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L34-L41)
- SQL local — O esquema não define `UNIQUE` para o par `orcamento_id` e `material_id`.

## Cálculos financeiros

### RN025 — Subtotal de cada material

**Descrição**

O subtotal de um item é a sua quantidade multiplicada pelo preço unitário. O cálculo usa os valores do vínculo e não aplica arredondamento explícito.

**Objetivo**

Determinar quanto cada insumo acrescenta ao preço da proposta, inclusive em quantidades fracionárias.

**Implementação**

- Classe [OrcamentoMaterial.java](../src/main/java/com/gestaocarpintaria/domain/OrcamentoMaterial.java)
- Método [`calcularSubtotal()`](../src/main/java/com/gestaocarpintaria/domain/OrcamentoMaterial.java#L29-L32)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`calculaValorTotal()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L34-L41)

---

### RN026 — Custo total dos materiais

**Descrição**

O sistema soma os subtotais de todos os itens ao calcular o valor final. O terminal exibe os itens e o total da proposta, sem apresentar o custo dos materiais em uma linha separada.

**Objetivo**

Considerar o custo de todos os insumos antes de acrescentar a mão de obra.

**Implementação**

- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`calculaValorTotal()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L34-L41)
- Classe [OrcamentoMaterial.java](../src/main/java/com/gestaocarpintaria/domain/OrcamentoMaterial.java)
- Método [`calcularSubtotal()`](../src/main/java/com/gestaocarpintaria/domain/OrcamentoMaterial.java#L29-L32)
- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`listarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L193-L211)

---

### RN027 — Valor total do orçamento

**Descrição**

O total é a soma do custo dos materiais com o valor da mão de obra, incluído uma única vez por orçamento. Serviços e medidas não geram cobranças automáticas. A cada consulta, o sistema recalcula o total com os valores gravados.

**Objetivo**

Mostrar ao profissional o preço da proposta com os insumos e o trabalho da carpintaria.

**Implementação**

- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`calculaValorTotal()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L34-L41)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`findAll()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L111-L137) e [`buscarMateriais()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L139-L156)
- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`listarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L204-L211)

## Status do orçamento

### RN028 — Status disponíveis

**Descrição**

O terminal permite selecionar `RASCUNHO`, `ENVIADO`, `APROVADO`, `REJEITADO` ou `CONCLUIDO`. A consulta interpreta o nome gravado de acordo com essa mesma lista. A opção de voltar e os números fora da lista não alteram o status, embora o menu exiba uma mensagem de sucesso.

**Objetivo**

Usar as mesmas opções de acompanhamento na consulta e na atualização das propostas.

**Implementação**

- Enum [StatusOrcamento.java](../src/main/java/com/gestaocarpintaria/domain/StatusOrcamento.java#L3-L9)
- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L500-L554)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`alterarStatus()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L83-L85)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`findAll()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L119-L126) e [`atualizarStatus()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L306-L316)
- SQL local — `orcamento.status_atual` é `varchar(20) NOT NULL`. O esquema não contém `CHECK` com os cinco nomes.

---

### RN035 — Mudança de status sem sequência obrigatória

**Descrição**

O usuário pode escolher qualquer um dos cinco status independentemente do atual, inclusive repetir a escolha ou voltar de `CONCLUIDO` para `RASCUNHO`. A atualização afeta apenas o status.

**Objetivo**

Permitir que o profissional registre diretamente a situação da proposta ou corrija uma escolha anterior.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L500-L549)
- Classe [Orcamento.java](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java)
- Método [`alterarStatus()`](../src/main/java/com/gestaocarpintaria/domain/Orcamento.java#L83-L85)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`atualizarStatus()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L306-L316)

---

### RN036 — Edição e exclusão em qualquer status

**Descrição**

Mesmo após aprovação ou conclusão, o usuário pode adicionar ou remover serviços, medidas e materiais, alterar a observação e a mão de obra ou excluir o orçamento. As restrições de remoção do último item continuam valendo em todos os status.

**Objetivo**

Permitir a revisão dos dados ou a retirada de uma proposta sem exigir uma mudança prévia de status.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Métodos [`editarOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L246-L278) e [`removerOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L219-L244)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Métodos [`findAll()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L111-L126) e [`remover()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L158-L190)

## Exclusão de orçamentos

### RN029 — Exclusão do orçamento e de seus componentes

**Descrição**

A exclusão remove, nesta ordem, as medidas dos serviços do orçamento, os serviços, os vínculos com materiais e o próprio orçamento. Preserva o cliente e todos os cadastros de materiais, mesmo os que ficam sem vínculos. Se a operação falhar, o repositório desfaz as exclusões da transação.

**Objetivo**

Retirar a proposta inteira sem deixar componentes órfãos ou comprometer cadastros usados em outros trabalhos.

**Implementação**

- Classe [OrcamentoMenu.java](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java)
- Método [`removerOrcamento()`](../src/main/java/com/gestaocarpintaria/ui/OrcamentoMenu.java#L219-L244)
- Classe [OrcamentoRepository.java](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java)
- Método [`remover()`](../src/main/java/com/gestaocarpintaria/repository/OrcamentoRepository.java#L158-L190)
- SQL local — As chaves `medida_servico_id_fkey`, `servico_orcamento_id_fkey` e `orcamento_material_orcamento_id_fkey` não têm `ON DELETE CASCADE`. O repositório executa as exclusões em uma transação.
