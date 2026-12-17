package com.gestaoorcamentos;

import com.gestaoorcamentos.domain.*;
import com.gestaoorcamentos.repository.ClienteRepository;
import com.gestaoorcamentos.repository.OrcamentoRepository;
import com.gestaoorcamentos.repository.ServicoRepository;
import com.gestaoorcamentos.service.ClienteService;
import com.gestaoorcamentos.service.OrcamentoService;
import com.gestaoorcamentos.service.ServicoService;
import com.gestaoorcamentos.ui.ClienteMenu;
import com.gestaoorcamentos.ui.MenuPrincipal;
import com.gestaoorcamentos.ui.OrcamentoMenu;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ClienteRepository clienteRepository = new ClienteRepository();
        ServicoRepository servicoRepository = new ServicoRepository();
        OrcamentoRepository orcamentoRepository = new OrcamentoRepository(servicoRepository);
        OrcamentoService orcamentoService = new OrcamentoService(orcamentoRepository, servicoRepository);
        ServicoService servicoService = new ServicoService(servicoRepository);
        OrcamentoMenu orcamentoMenu = new OrcamentoMenu(scanner, orcamentoRepository, clienteRepository, orcamentoService, servicoService, servicoRepository);
        ClienteService clienteService = new ClienteService(orcamentoRepository);
        ClienteMenu clienteMenu = new ClienteMenu(scanner, clienteRepository, clienteService);
        MenuPrincipal menuPrincipal = new MenuPrincipal(scanner, clienteMenu, orcamentoMenu);

        menuPrincipal.executar();
        scanner.close();
    }
}



