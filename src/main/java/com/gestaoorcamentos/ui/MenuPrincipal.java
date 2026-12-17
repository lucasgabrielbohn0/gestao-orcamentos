package com.gestaoorcamentos.ui;

import java.util.Scanner;

public class MenuPrincipal {
    private Scanner scanner;
    private ClienteMenu clienteMenu;
    private OrcamentoMenu orcamentoMenu;

    public MenuPrincipal(Scanner scanner, ClienteMenu clienteMenu, OrcamentoMenu orcamentoMenu) {
        this.scanner = scanner;
        this.clienteMenu = clienteMenu;
        this.orcamentoMenu = orcamentoMenu;
    }

    private void mostrarMenu() {
        System.out.println("\n===== GESTÃO DE ORÇAMENTOS PARA PRESTADORES DE SERVIÇOS =====\n");
        System.out.println("1 - Cadastrar Clientes");
        System.out.println("2 - Listar Clientes");
        System.out.println("3 - Remover Cliente ");
        System.out.println("4 - Editar Cliente ");
        System.out.println("5 - Cadastrar Orçamento");
        System.out.println("6 - Listar/Mostrar Orçamentos");
        System.out.println("7 - Editar Dados do Orçamento");
        System.out.println("8 - Remover Orçamento");
        System.out.println("0 - Sair");
    }

    public void executar() {
        int opcaoEscolhida;
        do {
            mostrarMenu();
            opcaoEscolhida = scanner.nextInt();
            scanner.nextLine();

            switch (opcaoEscolhida) {

                case 1:
                    clienteMenu.cadastrarCliente();
                    break;

                case 2:
                    clienteMenu.listarClientes();
                    break;

                case 3:
                    clienteMenu.removerCliente();
                    break;

                case 4:
                    clienteMenu.editarCliente();
                    break;

                case 5:
                    orcamentoMenu.cadastrarOrcamento();
                    break;

                case 6:
                    orcamentoMenu.listarOrcamento();
                    break;

                case 7:
                    orcamentoMenu.editarOrcamento();
                    break;

                case 8:
                    orcamentoMenu.removerOrcamento();
                    break;

                case 0:
                    System.out.println("encerrando o programa..");
                    break;

                default:
                    System.out.println("Opcao invalida");
                    break;
            }

        } while (opcaoEscolhida != 0);
    }


}
