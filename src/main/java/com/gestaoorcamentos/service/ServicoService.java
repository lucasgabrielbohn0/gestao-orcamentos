package com.gestaoorcamentos.service;

import com.gestaoorcamentos.domain.Orcamento;
import com.gestaoorcamentos.domain.Servico;
import com.gestaoorcamentos.repository.ServicoRepository;
import java.sql.SQLException;

public class ServicoService {
    private ServicoRepository servicoRepository;

    public ServicoService(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    public boolean removerMedida(Servico servico, int indiceMedida) throws SQLException {
        if (servico.quantidadeMedidas() <= 1){
            return false;
        }
        servicoRepository.removerMedida(servico.buscarPorIndice(indiceMedida).getId());
        servico.removerMedida(indiceMedida);
        return true;
    }

    public boolean validarTamanhoMedida(double tamanhoMedida){
        if (tamanhoMedida <= 0){
            return false;
        }
        return true;
    }
}
