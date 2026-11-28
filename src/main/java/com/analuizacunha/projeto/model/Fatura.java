package com.analuizacunha.projeto.model;

import com.analuizacunha.projeto.annotation.Id;
import com.analuizacunha.projeto.util.Util;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Fatura implements Serializable {
    @Id
    private int id;
    private double valorPago;
    private LocalDateTime dataPagamento;
    private Hospedagem hospedagem;

    public Fatura(double valorPago, Hospedagem hospedagem) {
        this.valorPago = valorPago;
        this.hospedagem = hospedagem;
        this.dataPagamento = LocalDateTime.now();
    }

    public String toString() {
        return "Id = " + id +
               "  Hospedagem = " + hospedagem.getId() +
               "  Cliente = " + hospedagem.getCliente().getNome() +
               "  Quarto = " + hospedagem.getAcomodacao().getNumeroDoQuarto() +
               "  Valor pago = " + Util.formatarMoeda(valorPago) +
               "  Data do pagamento = " + Util.localDateTimeToStr(dataPagamento);
    }

    public int getId() {
        return id;
    }
    public double getValorPago() {
        return valorPago;
    }
    public LocalDateTime getDataPagamento() {
        return dataPagamento;
    }
    public Hospedagem getHospedagem() {
        return hospedagem;
    }

    private void setId(int id) {
        this.id = id;
    }
    public void setValorPago(double valorPago) {
        this.valorPago = valorPago;
    }
    public void setDataPagamento(LocalDateTime dataPagamento) {
        this.dataPagamento = dataPagamento;
    }
    public void setHospedagem(Hospedagem hospedagem) {
        this.hospedagem = hospedagem;
    }
}
