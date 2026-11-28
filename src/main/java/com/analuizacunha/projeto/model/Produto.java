package com.analuizacunha.projeto.model;

import com.analuizacunha.projeto.annotation.Id;
import com.analuizacunha.projeto.util.Util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Produto implements Serializable {
    @Id
    private int id;
    private String nome;
    private double preco;
    private List<Consumo> consumos;

    public Produto(String nome, double preco) {
        this.nome = nome;
        this.preco = preco;
        this.consumos = new ArrayList<>();
    }

    public String toString() {
        return "Id = " + id +
               "  Nome = " + nome +
               "  Preço = " + Util.formatarMoeda(preco);
    }

    public int getId() {
        return id;
    }
    public String getNome() {
        return nome;
    }
    public double getPreco() {
        return preco;
    }
    public List<Consumo> getConsumos() {
        return consumos;
    }

    private void setId(int id) {
        this.id = id;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public void setPreco(double preco) {
        this.preco = preco;
    }
    public void setConsumos(List<Consumo> consumos) {
        this.consumos = consumos;
    }
}
