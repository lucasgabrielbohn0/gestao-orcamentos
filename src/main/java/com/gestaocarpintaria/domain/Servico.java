package com.gestaocarpintaria.domain;

import java.util.ArrayList;

public class Servico {
    private long id;
    private String nome;
    private String descricao;
    private ArrayList<Medida> medidas;

    public Servico(String nome, String descricao, Medida medida) {
        if (medida == null){
            throw new IllegalArgumentException("O serviço deve possuir pelo menos uma medida");
        }
        this.nome = nome;
        this.descricao = descricao;
        this.medidas = new ArrayList<>();
        this.medidas.add(medida);
    }

    public int quantidadeMedidas() {
        return medidas.size();
    }

    public void removerMedida(int indiceMedida) {
        medidas.remove(indiceMedida);
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void adicionarMedida(Medida medida) {
        medidas.add(medida);
    }

    public Medida buscarPorIndice(int indice) {
        return medidas.get(indice);
    }

    public ArrayList<Medida> getMedidas() {
        return medidas;
    }
}
