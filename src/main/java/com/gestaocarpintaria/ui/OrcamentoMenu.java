package com.gestaocarpintaria.ui;

import com.gestaocarpintaria.domain.*;
import com.gestaocarpintaria.repository.ClienteRepository;
import com.gestaocarpintaria.repository.OrcamentoRepository;
import com.gestaocarpintaria.repository.ServicoRepository;
import com.gestaocarpintaria.service.OrcamentoService;
import com.gestaocarpintaria.service.ServicoService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class OrcamentoMenu {
    private OrcamentoRepository orcamentoRepository;
    private Scanner scanner;
    private ClienteRepository clienteRepository;
    private OrcamentoService orcamentoService;
    private ServicoService servicoService;
    private ServicoRepository servicoRepository;

    public OrcamentoMenu(Scanner scanner, OrcamentoRepository orcamentoRepository, ClienteRepository clienteRepository, OrcamentoService orcamentoService, ServicoService servicoService, ServicoRepository servicoRepository) {
        this.scanner = scanner;
        this.orcamentoRepository = orcamentoRepository;
        this.clienteRepository = clienteRepository;
        this.orcamentoService = orcamentoService;
        this.servicoService = servicoService;
        this.servicoRepository = servicoRepository;

    }

    public void cadastrarOrcamento() {
        try {
            List<Cliente> clientes = clienteRepository.findAll();

            if (clientes.isEmpty()) {
                System.out.println("ainda nao possui clientes cadastrados");
            } else {
                System.out.println("====ESCOLHA O CLIENTE DO ORÇAMENTO====\n");

                for (Cliente cliente : clientes) {
                    System.out.println("ID: " + cliente.getId() + " | " +
                            "Nome: " + cliente.getNome());
                }

                System.out.println("Digite o ID do cliente do orçamento: ");
                long idClienteOrcamento = scanner.nextLong();
                scanner.nextLine();

                Cliente clienteOrcamento = null;
                for (int i = 0; i < clientes.size(); i++) {
                    if (clientes.get(i).getId() == idClienteOrcamento) {
                        clienteOrcamento = clientes.get(i);
                        break;
                    }
                }
                if (clienteOrcamento == null) {
                    System.out.println("cliente não encontrado");
                } else {
                    System.out.println("\nObservaçao do orçamento:");
                    String observacaoOrcamento = scanner.nextLine();

                    Orcamento orcamento = new Orcamento(clienteOrcamento, observacaoOrcamento);

                    System.out.println("=====SERVIÇO=====");
                    System.out.println("Digite o nome do Serviço");
                    String servicoNome = scanner.nextLine();

                    System.out.println("Digite a descrição do serviço");
                    String servicoDescricao = scanner.nextLine();


                    System.out.println("=====MEDIDAS=====");

                    Medida primeiraMedida = lerMedida();

                    Servico servico = new Servico(servicoNome, servicoDescricao, primeiraMedida);

                    cadastrarMedidasAdicionais(servico);

                    orcamento.adicionarServico(servico);

                    System.out.println("\n=====MATERIAL=====");
                    int infoMaterial;
                    do {
                        System.out.println("Nome do material:");
                        String nomeMaterial = scanner.nextLine();

                        System.out.println("Digite a unidade de medida deste material:");
                        String unidadeMedidaMaterial = scanner.nextLine();

                        Material material = new Material(nomeMaterial, unidadeMedidaMaterial);

                        System.out.println("Digite a quantidade deste material:");
                        BigDecimal quantidadeMaterial = lerQuantidadeMaterial();

                        System.out.println("Digite o preço unitario deste material:");
                        BigDecimal precoUnitarioMaterial = lerPrecoUnitario();

                        OrcamentoMaterial orcamentoMaterial = new OrcamentoMaterial(material, quantidadeMaterial, precoUnitarioMaterial);

                        orcamento.adicionarOrcamentoMaterial(orcamentoMaterial);


                        System.out.println("Deseja adicionar mais algum material?");
                        System.out.println("1 - sim");
                        System.out.println("2 - não");
                        infoMaterial = scanner.nextInt();
                        scanner.nextLine();
                        while (infoMaterial < 1 || infoMaterial > 2) {
                            System.out.println("numero invalido! digite novamente: ");
                            infoMaterial = scanner.nextInt();
                            scanner.nextLine();
                        }
                    } while (infoMaterial == 1);

                    System.out.println("Digite o valor da mão de obra: ");
                    definirMaoDeObra(orcamento);
                    orcamentoRepository.cadastrarCompleto(orcamento);

                    System.out.println("Orçamento cadastrado com sucesso!");
                }
            }
        } catch (SQLException erro) {
            System.out.println("erro na operação: " + erro);
        }
    }

    public void listarOrcamento() {
        try {
            List<Orcamento> orcamentos = orcamentoRepository.findAll();
            if (orcamentos.isEmpty()) {
                System.out.println("ainda nao possuem orçamentos cadastrados");
            } else {
                for (int i = 0; i < orcamentos.size(); i++) {
                    System.out.println((i + 1) + " - " + "Cliente: " + orcamentos.get(i).getCliente().getNome() + " | " + orcamentos.get(i).getObservacao());
                }
                int numeroOrcamentoEscolhido = scanner.nextInt();
                scanner.nextLine();
                int indiceOrcamentoEscolhido = numeroOrcamentoEscolhido - 1;
                if (numeroOrcamentoEscolhido > orcamentos.size() || numeroOrcamentoEscolhido <= 0) {
                    System.out.println("Orçamento Invalido");
                } else {
                    Orcamento orcamentoEscolhido = orcamentos.get(indiceOrcamentoEscolhido);
                    System.out.println("Nome do cliente: " + orcamentoEscolhido.getCliente().getNome());
                    System.out.println("Observaçao do serviço: " + orcamentoEscolhido.getObservacao() + "\n");

                    System.out.println("=======SERVIÇOS=======");

                    for (int i = 0; i < orcamentoEscolhido.quantidadeServico(); i++) {

                        System.out.println("\n--- Serviço " + (i + 1) + " ---");
                        System.out.println("Nome: " + orcamentoEscolhido.buscarIndiceServico(i).getNome());
                        System.out.println("Descrição: " + orcamentoEscolhido.buscarIndiceServico(i).getDescricao());

                        System.out.println("Medidas:");

                        for (int j = 0; j < orcamentoEscolhido.buscarIndiceServico(i).quantidadeMedidas(); j++) {
                            System.out.println("- " +
                                    orcamentoEscolhido.buscarIndiceServico(i).buscarPorIndice(j).getDescricao() + ": " +
                                    orcamentoEscolhido.buscarIndiceServico(i).buscarPorIndice(j).getValor() + " " +
                                    orcamentoEscolhido.buscarIndiceServico(i).buscarPorIndice(j).getUnidadeMedida()
                            );
                        }
                    }
                    System.out.println("\n===MATERIAIS===");
                    for (int i = 0; i < orcamentoEscolhido.quantidadeMaterial(); i++) {
                        System.out.println("Material: " + orcamentoEscolhido.buscarIndiceOrcamentoMaterial(i).getMaterial().getNome() + " " +
                                orcamentoEscolhido.buscarIndiceOrcamentoMaterial(i).getQuantidade() + " " +
                                orcamentoEscolhido.buscarIndiceOrcamentoMaterial(i).getMaterial().getUnidadeMedida() + " R$ " +
                                orcamentoEscolhido.buscarIndiceOrcamentoMaterial(i).getPrecoUnitario());
                    }

                    System.out.println("\n===STATUS ATUAL===");
                    System.out.println(orcamentoEscolhido.getStatusAtual());

                    System.out.println("\n===VALOR MÃO DE OBRA===");
                    System.out.println("O valor da mão de obra é: R$ " + orcamentoEscolhido.getValorMaoDeObra());

                    System.out.println("\n===DATA DE CRIAÇÃO===");
                    System.out.println("O orçamento foi criado em: " + orcamentoEscolhido.getDataCriacao() + "\n");

                    System.out.println("\n===VALOR TOTAL DO ORÇAMENTO===");
                    System.out.println("O valor total ficou: R$ " + orcamentoEscolhido.calculaValorTotal());
                }
            }
        } catch (SQLException erro) {
            System.out.println("erro na operação: " + erro.getMessage());
        }
    }

    public void removerOrcamento() {
        try {
            List<Orcamento> orcamentos = orcamentoRepository.findAll();
            int numeroOrcamentoRemover;
            int indiceOrcamentoRemover;
            if (orcamentos.isEmpty()) {
                System.out.println("Ainda nao possuem orçamentos cadastrados!");
            } else {
                System.out.println("Qual orçamento voce deseja remover?\n");
                for (int i = 0; i < orcamentos.size(); i++) {
                    System.out.println((i + 1) + " - " + "Cliente: " + orcamentos.get(i).getCliente().getNome() + " | " + orcamentos.get(i).getObservacao());
                }
                numeroOrcamentoRemover = scanner.nextInt();
                scanner.nextLine();
                indiceOrcamentoRemover = numeroOrcamentoRemover - 1;
                if (numeroOrcamentoRemover > orcamentos.size() || numeroOrcamentoRemover <= 0) {
                    System.out.println("digite um numero valido");
                } else {
                    orcamentoRepository.remover(orcamentos.get(indiceOrcamentoRemover).getId());
                    System.out.println("orçamento removido com sucesso!");
                }
            }
        } catch (SQLException erro) {
            System.out.println("erro na operação: " + erro.getMessage());
        }
    }

    public void editarOrcamento() {
        try {
            List<Orcamento> orcamentos = orcamentoRepository.findAll();
            int numeroOrcamentoEditar;
            int indiceOrcamentoEditar;
            if (orcamentos.isEmpty()) {
                System.out.println("Ainda não possuem Orçamentos cadastrados!");
            } else {
                System.out.println("Qual orçamento voce deseja editar?\n");
                for (int i = 0; i < orcamentos.size(); i++) {
                    System.out.println((i + 1) + " - " + "Cliente: " + orcamentos.get(i).getCliente().getNome() + " | " + orcamentos.get(i).getObservacao());
                }
                numeroOrcamentoEditar = scanner.nextInt();
                scanner.nextLine();
                indiceOrcamentoEditar = numeroOrcamentoEditar - 1;
                if (numeroOrcamentoEditar > orcamentos.size() || numeroOrcamentoEditar <= 0) {
                    System.out.println("Numero invalido");
                } else {
                    Orcamento orcamentoEditar = orcamentos.get(indiceOrcamentoEditar);
                    int opcaoEditar;
                    do {
                        System.out.println("\n===O QUE VOCE DESEJA EDITAR?===\n");
                        System.out.println("1 - Serviço");
                        System.out.println("2 - Medida ");
                        System.out.println("3 - Material ");
                        System.out.println("4 - Observaçao ");
                        System.out.println("5 - Valor Mao De Obra ");
                        System.out.println("6 - Status ");
                        System.out.println("0 - Voltar");
                        opcaoEditar = scanner.nextInt();
                        scanner.nextLine();

                        switch (opcaoEditar) {
                            case 1:
                                System.out.println("1 - Adicionar Serviço");
                                System.out.println("2 - Remover Serviço");
                                System.out.println("0 - Voltar");
                                int opcaoEditarServico = scanner.nextInt();
                                scanner.nextLine();

                                switch (opcaoEditarServico) {

                                    case 1:
                                        System.out.println("===SERVIÇO===\n");

                                        System.out.println("Adicione o nome do serviço");
                                        String servicoNome = scanner.nextLine();

                                        System.out.println("Adicione a descriçao do serviço");
                                        String servicoDescricao = scanner.nextLine();

                                        Medida primeiraMedida = lerMedida();

                                        Servico servico = new Servico(servicoNome, servicoDescricao, primeiraMedida);

                                        cadastrarMedidasAdicionais(servico);

                                        orcamentoRepository.cadastrarServicoCompleto(orcamentoEditar, servico);
                                        orcamentoEditar.adicionarServico(servico);

                                        System.out.println("serviço adicionado com sucesso!");
                                        break;

                                    case 2:
                                        int numeroServicoRemover;

                                        for (int i = 0; i < orcamentoEditar.quantidadeServico(); i++) {
                                            System.out.println((i + 1) + " - " + "Serviço: " + orcamentoEditar.buscarIndiceServico(i).getNome());
                                        }
                                        numeroServicoRemover = scanner.nextInt();
                                        scanner.nextLine();

                                        if (numeroServicoRemover > orcamentoEditar.quantidadeServico() || numeroServicoRemover <= 0) {
                                            System.out.println("Numero invalido");
                                        } else {
                                            int indiceServicoRemover;
                                            indiceServicoRemover = numeroServicoRemover - 1;
                                            boolean remover = orcamentoService.removerServico(orcamentoEditar, indiceServicoRemover);
                                            if (remover) {
                                                System.out.println("Serviço removido com sucesso!");
                                            } else {
                                                System.out.println("Não é possivel remover o unico serviço cadastrado");
                                            }
                                        }
                                        break;

                                    case 0:
                                        System.out.println("Voltando..");
                                        break;

                                    default:
                                        System.out.println("opçao invalida");
                                }
                                break;

                            case 2:

                                System.out.println("Escolha o serviço para editar as medidas");
                                int numeroServicoEditar;
                                int indiceServicoEditar;
                                for (int i = 0; i < orcamentoEditar.quantidadeServico(); i++) {
                                    System.out.println((i + 1) + " - " + "Serviço: " + orcamentoEditar.buscarIndiceServico(i).getNome());

                                }
                                numeroServicoEditar = scanner.nextInt();
                                scanner.nextLine();
                                if (numeroServicoEditar > orcamentoEditar.quantidadeServico() || numeroServicoEditar <= 0) {
                                    System.out.println("numero invalido");
                                } else {
                                    indiceServicoEditar = numeroServicoEditar - 1;
                                    Servico servicoEditar = orcamentoEditar.buscarIndiceServico(indiceServicoEditar);

                                    System.out.println("1 - Adicionar Medida");
                                    System.out.println("2 - Remover Medida");
                                    System.out.println("0 - Voltar");
                                    int opcaoEditarMedida = scanner.nextInt();
                                    scanner.nextLine();

                                    switch (opcaoEditarMedida) {
                                        case 1:
                                            System.out.println("Adicione a descriçao da medida");
                                            String medidaDescricao = scanner.nextLine();

                                            System.out.println("Digite o tamanho da medida");
                                            double valor = lerTamanhoMedida();


                                            System.out.println("Adicione a unidade de medida");
                                            String unidadeMedida = scanner.nextLine();

                                            Medida medida = new Medida(medidaDescricao, valor, unidadeMedida);

                                            servicoRepository.adicionarMedida(medida, servicoEditar);
                                            servicoEditar.adicionarMedida(medida);

                                            System.out.println("Medida cadastrada com sucesso!");
                                            break;

                                        case 2:
                                            int numeroMedidaRemover;

                                            for (int i = 0; i < servicoEditar.quantidadeMedidas(); i++) {
                                                System.out.println((i + 1) + " - " + "Medida: " + servicoEditar.buscarPorIndice(i).getDescricao());
                                            }
                                            numeroMedidaRemover = scanner.nextInt();
                                            scanner.nextLine();
                                            if (numeroMedidaRemover > servicoEditar.quantidadeMedidas() || numeroMedidaRemover <= 0) {
                                                System.out.println("numero invalido");
                                            } else {
                                                int indiceMedidaRemover;
                                                indiceMedidaRemover = numeroMedidaRemover - 1;
                                                boolean remover = servicoService.removerMedida(servicoEditar, indiceMedidaRemover);
                                                if (remover) {
                                                    System.out.println("Medida removida com sucesso!");
                                                } else {
                                                    System.out.println("Não é possivel remover a unica medida cadastrada");
                                                }
                                            }
                                            break;

                                        case 0:
                                            System.out.println("saindo..");
                                            break;

                                        default:
                                            System.out.println("opçao invalida");
                                    }

                                }
                                break;

                            case 3:
                                System.out.println("1 - Adicionar Material");
                                System.out.println("2 - Remover Material");
                                System.out.println("0 - Voltar");
                                int opcaoEditarMaterial = scanner.nextInt();
                                scanner.nextLine();
                                switch (opcaoEditarMaterial) {
                                    case 1:
                                        System.out.println("Nome do material:");
                                        String nomeMaterial = scanner.nextLine();

                                        System.out.println("Digite a unidade de medida deste material:");
                                        String unidadeMedidaMaterial = scanner.nextLine();

                                        Material material = new Material(nomeMaterial, unidadeMedidaMaterial);

                                        System.out.println("Digite a quantidade deste material:");
                                        BigDecimal quantidadeMaterial = lerQuantidadeMaterial();


                                        System.out.println("Digite o preço unitario deste material:");
                                        BigDecimal precoUnitarioMaterial = lerPrecoUnitario();


                                        OrcamentoMaterial orcamentoMaterial = new OrcamentoMaterial(material, quantidadeMaterial, precoUnitarioMaterial);

                                        orcamentoRepository.adicionarMaterial(orcamentoEditar, orcamentoMaterial);
                                        orcamentoEditar.adicionarOrcamentoMaterial(orcamentoMaterial);

                                        System.out.println("Material Adicionado com Sucesso!");
                                        break;

                                    case 2:
                                        int numeroMaterialRemover;

                                        for (int i = 0; i < orcamentoEditar.quantidadeMaterial(); i++) {
                                            System.out.println((i + 1) + " - " + "Material: " + orcamentoEditar.buscarIndiceOrcamentoMaterial(i).getMaterial().getNome());
                                        }
                                        numeroMaterialRemover = scanner.nextInt();
                                        scanner.nextLine();

                                        if (numeroMaterialRemover > orcamentoEditar.quantidadeMaterial() || numeroMaterialRemover <= 0) {
                                            System.out.println("numero invalido");
                                        } else {
                                            int indiceMaterialRemover;
                                            indiceMaterialRemover = numeroMaterialRemover - 1;
                                            boolean remover = orcamentoService.removerMaterial(orcamentoEditar, indiceMaterialRemover);
                                            if (remover) {
                                                System.out.println("Material removido com sucesso!");
                                            } else {
                                                System.out.println("Não é possivel remover o unico material cadastrado!");
                                            }
                                        }
                                        break;

                                    case 0:
                                        System.out.println("voltando..");
                                        break;

                                    default:
                                        System.out.println("opção inválida");

                                }
                                break;

                            case 4:
                                System.out.println("Digite a nova observação");
                                String novaObservacao = scanner.nextLine();

                                orcamentoEditar.setObservacao(novaObservacao);
                                orcamentoRepository.atualizarObservacao(orcamentoEditar);

                                System.out.println("Observaçao atualizada com sucesso!");
                                break;

                            case 5:
                                System.out.println("Digite o novo valor da mão de obra");
                                definirMaoDeObra(orcamentoEditar);
                                orcamentoRepository.atualizarValorMaoDeObra(orcamentoEditar);

                                System.out.println("Valor da mão de obra atualizado com sucesso");
                                break;

                            case 6:
                                System.out.println("Selecione o novo Status do orçamento");
                                System.out.println("1 - Rascunho");
                                System.out.println("2 - Enviado");
                                System.out.println("3 - Aprovado");
                                System.out.println("4 - Rejeitado");
                                System.out.println("5 - Concluido");
                                System.out.println("0 - Voltar");
                                int opcaoStatus = scanner.nextInt();
                                scanner.nextLine();

                                switch (opcaoStatus) {

                                    case 1:
                                        orcamentoEditar.alterarStatus(StatusOrcamento.RASCUNHO);
                                        orcamentoRepository.atualizarStatus(orcamentoEditar);
                                        System.out.println("Status alterado com sucesso!");
                                        break;

                                    case 2:
                                        orcamentoEditar.alterarStatus(StatusOrcamento.ENVIADO);
                                        orcamentoRepository.atualizarStatus(orcamentoEditar);
                                        System.out.println("Status alterado com sucesso");
                                        break;

                                    case 3:
                                        orcamentoEditar.alterarStatus(StatusOrcamento.APROVADO);
                                        orcamentoRepository.atualizarStatus(orcamentoEditar);
                                        System.out.println("Status alterado com sucesso");
                                        break;

                                    case 4:
                                        orcamentoEditar.alterarStatus(StatusOrcamento.REJEITADO);
                                        orcamentoRepository.atualizarStatus(orcamentoEditar);
                                        System.out.println("Status alterado com sucesso");
                                        break;

                                    case 5:
                                        orcamentoEditar.alterarStatus(StatusOrcamento.CONCLUIDO);
                                        orcamentoRepository.atualizarStatus(orcamentoEditar);
                                        System.out.println("Status alterado com sucesso");
                                        break;

                                    case 0:

                                        System.out.println("voltando...");
                                        break;

                                    default:
                                        System.out.println("opçao invalida.");

                                }

                                System.out.println("Novo Status atualizado com sucesso!");
                                break;

                            case 0:
                                System.out.println("saindo...");
                                break;

                            default:
                                System.out.println("Opçao invalida");
                        }
                    } while (opcaoEditar != 0);
                }
            }
        } catch (SQLException erro) {
            System.out.println("erro na operação: " + erro.getMessage());
        }
    }

    private Medida lerMedida() {

        System.out.println("Adicione a descriçao da medida");
        String medidaDescricao = scanner.nextLine();

        System.out.println("Digite o tamanho da medida");
        double tamanhoMedida = lerTamanhoMedida();

        System.out.println("Adicione a unidade de medida");
        String unidadeMedida = scanner.nextLine();

        return new Medida(medidaDescricao, tamanhoMedida, unidadeMedida);
    }

    private void cadastrarMedidasAdicionais(Servico servico) {

        int infoMedida;
        do {
            System.out.println("Deseja adicionar mais alguma medida?");
            System.out.println("1 - sim");
            System.out.println("2 - não");
            infoMedida = scanner.nextInt();
            scanner.nextLine();
            while (infoMedida < 1 || infoMedida > 2) {
                System.out.println("numero invalido! digite novamente: ");
                infoMedida = scanner.nextInt();
                scanner.nextLine();
            }
            if (infoMedida == 1) {
                Medida medida = lerMedida();
                servico.adicionarMedida(medida);
            }
        } while (infoMedida == 1);

    }

    private BigDecimal lerBigDecimal() {
        while (true) {
            try {
                BigDecimal valor = scanner.nextBigDecimal();
                scanner.nextLine();
                return valor;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Digite um valor numérico valido");
            }
        }
    }

    private void definirMaoDeObra(Orcamento orcamento) {
        while (true) {
            try {
                BigDecimal valor = lerBigDecimal();
                orcamento.setValorMaoDeObra(valor);
                return;

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                System.out.println("tente novamente");
            }
        }
    }

    private BigDecimal lerQuantidadeMaterial() {
        BigDecimal quantidadeMaterial = scanner.nextBigDecimal();
        scanner.nextLine();
        while (!orcamentoService.validarQuantidadeMaterial(quantidadeMaterial)) {
            System.out.println("Quantidade de material invalida! Tente novamente: ");
            quantidadeMaterial = scanner.nextBigDecimal();
            scanner.nextLine();
        }
        return quantidadeMaterial;
    }

    private BigDecimal lerPrecoUnitario() {
        BigDecimal precoUnitario = scanner.nextBigDecimal();
        scanner.nextLine();
        while (!orcamentoService.validarPrecoUnitario(precoUnitario)) {
            System.out.println("O preço unitario não pode ser negativo! Tente novamente:  ");
            precoUnitario = scanner.nextBigDecimal();
            scanner.nextLine();
        }
        return precoUnitario;
    }

    private double lerTamanhoMedida() {
        double tamanhoMedida = scanner.nextDouble();
        scanner.nextLine();
        while (!servicoService.validarTamanhoMedida(tamanhoMedida)) {
            System.out.println("Valor da medida invalido! Tente novamente: ");
            tamanhoMedida = scanner.nextDouble();
            scanner.nextLine();
        }
        return tamanhoMedida;
    }
}
