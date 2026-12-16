package com.gestaocarpintaria.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

public class Orcamento {
    private long id;
    private Cliente cliente;
    private ArrayList<Servico> servicos;
    private ArrayList<OrcamentoMaterial> materiais;
    private BigDecimal valorMaoDeObra = BigDecimal.ZERO;
    private String observacao;
    private StatusOrcamento statusAtual;
    private LocalDate dataCriacao;

    public Orcamento(Cliente cliente, String observacao) {
        this.cliente = cliente;
        this.observacao = observacao;
        this.dataCriacao = LocalDate.now();
        this.statusAtual = StatusOrcamento.RASCUNHO;
        this.servicos = new ArrayList<>();
        this.materiais = new ArrayList<>();
    }

    public Orcamento(long id, Cliente cliente, String observacao, BigDecimal valorMaoDeObra, StatusOrcamento statusAtual, LocalDate dataCriacao) {
        this(cliente, observacao);
        this.id = id;
        validarMaoDeObra(valorMaoDeObra);
        this.valorMaoDeObra = valorMaoDeObra;
        this.statusAtual = statusAtual;
        this.dataCriacao = dataCriacao;
    }

    public BigDecimal calculaValorTotal() {
        BigDecimal valorTotalMateriais = BigDecimal.ZERO;
        for (int i = 0; i < materiais.size(); i++) {
            valorTotalMateriais = valorTotalMateriais.add(materiais.get(i).calcularSubtotal());
        }
        BigDecimal valorTotal = valorTotalMateriais.add(valorMaoDeObra);
        return valorTotal;
    }

    public int quantidadeServico() {
        return servicos.size();
    }

    public void removerServico(int indiceServico) {
        servicos.remove(indiceServico);
    }

    public int quantidadeMaterial() {
        return materiais.size();
    }

    public void removerMaterial(int indiceMaterial) {
        materiais.remove(indiceMaterial);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public BigDecimal getValorMaoDeObra() {
        return valorMaoDeObra;
    }

    public void setValorMaoDeObra(BigDecimal valorMaoDeObra) {
        validarMaoDeObra(valorMaoDeObra);
        this.valorMaoDeObra = valorMaoDeObra;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public StatusOrcamento getStatusAtual() {
        return statusAtual;
    }

    public void alterarStatus(StatusOrcamento novoStatus) {
        this.statusAtual = novoStatus;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public Servico buscarIndiceServico(int indice) {
        return servicos.get(indice);
    }

    public void adicionarServico(Servico servico) {
        servicos.add(servico);
    }

    public OrcamentoMaterial buscarIndiceOrcamentoMaterial(int indice) {
        return materiais.get(indice);
    }

    public void adicionarOrcamentoMaterial(OrcamentoMaterial orcamentoMaterial) {
        materiais.add(orcamentoMaterial);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public ArrayList<Servico> getServicos() {
        return servicos;
    }

    public ArrayList<OrcamentoMaterial> getMateriais() {
        return materiais;
    }

    private void validarMaoDeObra(BigDecimal valorMaoDeObra) {
        if (valorMaoDeObra == null || valorMaoDeObra.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O valor da mão de obra é obrigatorio e não pode ser negativo");
        }
    }
}
