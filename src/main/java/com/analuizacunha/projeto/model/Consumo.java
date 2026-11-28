package com.analuizacunha.projeto.model;

import com.analuizacunha.projeto.annotation.Id;
import com.analuizacunha.projeto.util.Util;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Consumo implements Serializable {
    @Id
    private int id;
    private LocalDateTime dataHora;
    private int quantidade;
    private double preco;
    private Hospedagem hospedagem;
    private Produto produto;

    public Consumo(int quantidade, Hospedagem hospedagem, Produto produto) {
        this.quantidade = quantidade;
        this.hospedagem = hospedagem;
        this.produto = produto;
        this.dataHora = LocalDateTime.now();
        this.preco = produto.getPreco();
    }

    public double calcularValor() {
        return quantidade * preco;
    }

    public String toString() {
        return "Id = " + id +
               "  Hospedagem = " + hospedagem.getId() +
               "  Produto = " + produto.getNome() +
               "  Quantidade = " + quantidade +
               "  Preço = " + Util.formatarMoeda(preco) +
               "  Data/hora = " + Util.localDateTimeToStr(dataHora) +
               "  Valor = " + Util.formatarMoeda(calcularValor());
    }

    public int getId() {
        return id;
    }
    public LocalDateTime getDataHora() {
        return dataHora;
    }
    public int getQuantidade() {
        return quantidade;
    }
    public double getPreco() {
        return preco;
    }
    public Hospedagem getHospedagem() {
        return hospedagem;
    }
    public Produto getProduto() {
        return produto;
    }

    private void setId(int id) {
        this.id = id;
    }
    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
    public void setPreco(double preco) {
        this.preco = preco;
    }
    public void setHospedagem(Hospedagem hospedagem) {
        this.hospedagem = hospedagem;
    }
    public void setProduto(Produto produto) {
        this.produto = produto;
    }
}
