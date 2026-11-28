package com.analuizacunha.projeto.model;

import com.analuizacunha.projeto.annotation.Id;
import com.analuizacunha.projeto.util.Util;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Hospedagem implements Serializable {
    @Id
    private int id;
    private LocalDateTime dataHoraEntradaPrevista;
    private LocalDateTime dataHoraSaidaPrevista;
    private LocalDateTime dataHoraEntradaReal;
    private LocalDateTime dataHoraSaidaReal;
    private double precoDaDiaria;
    private Cliente cliente;
    private Acomodacao acomodacao;
    private List<Consumo> consumos;
    private Fatura fatura;

    public Hospedagem(LocalDateTime dataHoraEntradaPrevista, LocalDateTime dataHoraSaidaPrevista,
                      Cliente cliente, Acomodacao acomodacao) {
        this.dataHoraEntradaPrevista = dataHoraEntradaPrevista;
        this.dataHoraSaidaPrevista = dataHoraSaidaPrevista;
        this.cliente = cliente;
        this.acomodacao = acomodacao;
        this.precoDaDiaria = acomodacao.getPrecoDaDiaria();
        this.consumos = new ArrayList<>();
    }

    public String getSituacao() {
        if (dataHoraEntradaReal == null)
            return "Reservada";
        if (dataHoraSaidaReal == null)
            return "Em andamento";
        return "Encerrada";
    }

    public long calcularQuantidadeDeDiarias() {
        long dias = ChronoUnit.DAYS.between(dataHoraEntradaPrevista.toLocalDate(),
                                            dataHoraSaidaPrevista.toLocalDate());
        if (dias < 1)
            dias = 1;
        return dias;
    }

    public double calcularValorDasDiarias() {
        return calcularQuantidadeDeDiarias() * precoDaDiaria;
    }

    public double calcularValorDosConsumos() {
        double valor = 0;
        for (Consumo consumo : consumos) {
            valor = valor + consumo.calcularValor();
        }
        return valor;
    }

    public double calcularValorTotal() {
        return calcularValorDasDiarias() + calcularValorDosConsumos();
    }

    public String toString() {
        return "Id = " + id +
               "  Cliente = " + cliente.getNome() +
               "  Quarto = " + acomodacao.getNumeroDoQuarto() +
               "  Entrada prevista = " + Util.localDateTimeToStr(dataHoraEntradaPrevista) +
               "  Saída prevista = " + Util.localDateTimeToStr(dataHoraSaidaPrevista) +
               "  Entrada real = " + Util.localDateTimeToStr(dataHoraEntradaReal) +
               "  Saída real = " + Util.localDateTimeToStr(dataHoraSaidaReal) +
               "  Diária = " + Util.formatarMoeda(precoDaDiaria) +
               "  Situação = " + getSituacao();
    }

    public int getId() {
        return id;
    }
    public LocalDateTime getDataHoraEntradaPrevista() {
        return dataHoraEntradaPrevista;
    }
    public LocalDateTime getDataHoraSaidaPrevista() {
        return dataHoraSaidaPrevista;
    }
    public LocalDateTime getDataHoraEntradaReal() {
        return dataHoraEntradaReal;
    }
    public LocalDateTime getDataHoraSaidaReal() {
        return dataHoraSaidaReal;
    }
    public double getPrecoDaDiaria() {
        return precoDaDiaria;
    }
    public Cliente getCliente() {
        return cliente;
    }
    public Acomodacao getAcomodacao() {
        return acomodacao;
    }
    public List<Consumo> getConsumos() {
        return consumos;
    }
    public Fatura getFatura() {
        return fatura;
    }

    private void setId(int id) {
        this.id = id;
    }
    public void setDataHoraEntradaPrevista(LocalDateTime dataHoraEntradaPrevista) {
        this.dataHoraEntradaPrevista = dataHoraEntradaPrevista;
    }
    public void setDataHoraSaidaPrevista(LocalDateTime dataHoraSaidaPrevista) {
        this.dataHoraSaidaPrevista = dataHoraSaidaPrevista;
    }
    public void setDataHoraEntradaReal(LocalDateTime dataHoraEntradaReal) {
        this.dataHoraEntradaReal = dataHoraEntradaReal;
    }
    public void setDataHoraSaidaReal(LocalDateTime dataHoraSaidaReal) {
        this.dataHoraSaidaReal = dataHoraSaidaReal;
    }
    public void setPrecoDaDiaria(double precoDaDiaria) {
        this.precoDaDiaria = precoDaDiaria;
    }
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
    public void setAcomodacao(Acomodacao acomodacao) {
        this.acomodacao = acomodacao;
    }
    public void setConsumos(List<Consumo> consumos) {
        this.consumos = consumos;
    }
    public void setFatura(Fatura fatura) {
        this.fatura = fatura;
    }
}
