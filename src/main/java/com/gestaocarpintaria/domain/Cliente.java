package com.gestaocarpintaria.domain;

import com.gestaocarpintaria.repository.ClienteRepository;

public class Cliente {
    private String nome;
    private String email;
    private String numeroTelefone;
    private Long id;

    public Cliente(Long id, String nome, String numeroTelefone, String email){
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.numeroTelefone = numeroTelefone;
    }

    public Cliente(String nome, String numeroTelefone, String email){
        this.nome = nome;
        this.email = email;
        this.numeroTelefone = numeroTelefone;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getNumeroTelefone() {
        return numeroTelefone;
    }

}

