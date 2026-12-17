package com.gestaoorcamentos.service;

import com.gestaoorcamentos.domain.Orcamento;
import com.gestaoorcamentos.repository.OrcamentoRepository;
import com.gestaoorcamentos.repository.ServicoRepository;

import java.math.BigDecimal;
import java.sql.SQLException;

public class OrcamentoService {
    private OrcamentoRepository orcamentoRepository;
    private ServicoRepository servicoRepository;

    public OrcamentoService(OrcamentoRepository orcamentoRepository, ServicoRepository servicoRepository) {
        this.orcamentoRepository = orcamentoRepository;
        this.servicoRepository = servicoRepository;
    }

    public boolean removerServico(Orcamento orcamento, int indiceServico) throws SQLException {
        if (orcamento.quantidadeServico() <= 1) {
            return false;
        }
        servicoRepository.removerServico(orcamento.buscarIndiceServico(indiceServico).getId());
        orcamento.removerServico(indiceServico);
        return true;
    }

    public boolean removerMaterial(Orcamento orcamento, int indiceMaterial) throws SQLException {
        if (orcamento.quantidadeMaterial() <= 1){
            return false;
        }
        orcamentoRepository.removerMaterial(orcamento.buscarIndiceOrcamentoMaterial(indiceMaterial).getId());
        orcamento.removerMaterial(indiceMaterial);
        return true;
    }

    public boolean validarQuantidadeMaterial(BigDecimal quantidadeMaterial){
        if (quantidadeMaterial.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return true;
    }

    public boolean validarPrecoUnitario(BigDecimal precoUnitario ){
        if (precoUnitario.compareTo(BigDecimal.ZERO) < 0){
            return false;
        }
        return true;
    }
}
