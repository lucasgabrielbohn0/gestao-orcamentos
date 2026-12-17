package com.gestaocarpintaria.domain;

public class Medida {
    private Long id;
    private double valor;
    private String unidadeMedida;
    private String descricao;

    public Medida(String descricao, double valor, String unidadeMedida ){
        this.descricao = descricao;
        this.valor = valor;
        this.unidadeMedida = unidadeMedida;
    }

    public double getValor() {
        return valor;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public String getDescricao() {
        return descricao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}

