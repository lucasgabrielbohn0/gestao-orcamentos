package com.gestaocarpintaria.ui;

import com.gestaocarpintaria.domain.Cliente;
import com.gestaocarpintaria.repository.ClienteRepository;
import com.gestaocarpintaria.service.ClienteService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ClienteMenu {
    private Scanner scanner;
    private ClienteRepository clienteRepository;
    private ClienteService clienteService;

    public ClienteMenu(Scanner scanner, ClienteRepository clienteRepository, ClienteService clienteService) {
        this.scanner = scanner;
        this.clienteRepository = clienteRepository;
        this.clienteService = clienteService;
    }

    public void cadastrarCliente() {
        System.out.println("Digite o seu Nome: ");
        String nome = scanner.nextLine();
        while (!clienteService.validarNome(nome)) {
            System.out.println("Nome invalido! tente novamente");
            nome = scanner.nextLine();
        }

        System.out.println("Digite o seu Telefone: ");
        String numeroTelefone = scanner.nextLine();
        while (!clienteService.validarTelefone(numeroTelefone)) {
            System.out.println("Telefone invalido! tente novamente!");
            numeroTelefone = scanner.nextLine();
        }

        System.out.println("Digite o seu Email: (opcional) ");
        String email = scanner.nextLine();

        Cliente cliente = new Cliente(nome, numeroTelefone, email);

        try {
            clienteRepository.Cadastrar(cliente);
            System.out.println("Cliente Cadastrado com Sucesso! ");
        } catch (SQLException erro) {
            System.out.println("erro na operação: " + erro.getMessage());
        }
    }

    public void listarClientes() {

        try {
            List<Cliente> clientes = clienteRepository.findAll();

            if (clientes.isEmpty()) {
                System.out.println("não possuem clientes cadastrados!");
            } else {
                System.out.println("====Clientes Cadastrados====\n");
                for (Cliente cliente : clientes) {
                    System.out.println("id: " + cliente.getId());
                    System.out.println("nome: " + cliente.getNome());
                    System.out.println("numero de telefone: " + cliente.getNumeroTelefone());
                    System.out.println("email: " + cliente.getEmail() + "\n" + "");
                }
            }
        } catch (SQLException erro) {
            System.out.println("erro na operação: " + erro.getMessage());
        }
    }

    public void removerCliente() {

        try {
            List<Cliente> clientes = clienteRepository.findAll();
            if (clientes.isEmpty()) {
                System.out.println("Ainda nao possuem clientes cadastrados!");
            } else {
                System.out.println("Clientes cadastrados: ");
                for (Cliente cliente : clientes) {
                    System.out.println("ID: " + cliente.getId() + " | " +
                            "Nome: " + cliente.getNome());
                }
                System.out.println("Digite o ID do cliente que deseja remover: ");
                long idClienteRemover = scanner.nextLong();
                scanner.nextLine();

                Cliente clienteRemover = null;
                for (int i = 0; i < clientes.size(); i++) {
                    if (clientes.get(i).getId() == idClienteRemover) {
                        clienteRemover = clientes.get(i);
                        break;
                    }
                }
                if (clienteRemover == null) {
                    System.out.println("cliente não encontrado");
                } else {
                    if (clienteService.clientePossuiOrcamento(clienteRemover)) {
                        System.out.println("não é possivel remover clientes ligados a orçamentos!");
                    } else {
                        int linhasExcluidas = clienteRepository.remover(clienteRemover.getId());
                        if (linhasExcluidas == 1) {
                            System.out.println("Cliente removido com sucesso! ");
                        } else {
                            System.out.println("Nenhum cliente foi removido! ");
                        }
                    }
                }
            }

        } catch (SQLException erro) {
            System.out.println("erro na operação " + erro.getMessage());
        }
    }

    public void editarCliente() {

        try {
            List<Cliente> clientes = clienteRepository.findAll();

            if (clientes.isEmpty()) {
                System.out.println("Ainda nao possuem clientes cadastrados");
            } else {
                System.out.println("Qual Cliente Voce Deseja Editar?");
                for (Cliente cliente : clientes) {
                    System.out.println("ID: " + cliente.getId() + " | " +
                            "Nome: " + cliente.getNome());
                }
                System.out.println("Digite o ID do cliente que deseja editar: ");
                long idClienteEditar = scanner.nextLong();
                scanner.nextLine();

                Cliente clienteEditar = null;
                for (int i = 0; i < clientes.size(); i++) {
                    if (clientes.get(i).getId() == idClienteEditar) {
                        clienteEditar = clientes.get(i);
                        break;
                    }
                }
                if (clienteEditar == null) {
                    System.out.println("Cliente não encontrado! ");
                } else {
                    System.out.println("Digite o novo nome: ");
                    String novoNome = scanner.nextLine();
                    while (!clienteService.validarNome(novoNome)) {
                        System.out.println("Nome invalido! tente novamente:");
                        novoNome = scanner.nextLine();
                    }

                    System.out.println("Digite o Novo Telefone: ");
                    String novoNumeroTelefone = scanner.nextLine();
                    while (!clienteService.validarTelefone(novoNumeroTelefone)) {
                        System.out.println("Numero invalido! tente novamente:");
                        novoNumeroTelefone = scanner.nextLine();
                    }

                    System.out.println("Digite o Novo Email: ");
                    String novoEmail = scanner.nextLine();

                    int linhasEditadas = clienteRepository.editar(novoNome, novoNumeroTelefone, novoEmail, clienteEditar.getId());
                    if (linhasEditadas == 1) {
                        System.out.println("Cliente editado com sucesso! ");
                    } else {
                        System.out.println("Nenhum cliente foi atualizado");
                    }
                }
            }

        } catch (SQLException erro) {
            System.out.println("erro na operação: " + erro.getMessage());
        } catch (Exception e) {
            System.out.println("erro na operação: " + e.getMessage());
        }
    }
}
