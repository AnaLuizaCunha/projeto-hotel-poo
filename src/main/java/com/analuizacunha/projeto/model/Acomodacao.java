package com.analuizacunha.projeto.model;

import com.analuizacunha.projeto.annotation.Id;
import com.analuizacunha.projeto.util.Util;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Acomodacao implements Serializable {
    @Id
    private int id;
    private int numeroDoQuarto;
    private double precoDaDiaria;
    private List<Hospedagem> hospedagens;

    public Acomodacao(int numeroDoQuarto, double precoDaDiaria) {
        this.numeroDoQuarto = numeroDoQuarto;
        this.precoDaDiaria = precoDaDiaria;
        this.hospedagens = new ArrayList<>();
    }

    // Se o cliente saiu antes do previsto, a hospedagem termina na saída real.
    public boolean estaDisponivel(LocalDateTime entrada, LocalDateTime saida) {
        for (Hospedagem hospedagem : hospedagens) {
            LocalDateTime fim = hospedagem.getDataHoraSaidaPrevista();
            if (hospedagem.getDataHoraSaidaReal() != null &&
                    hospedagem.getDataHoraSaidaReal().isBefore(fim))
                fim = hospedagem.getDataHoraSaidaReal();

            if (entrada.isBefore(fim) && saida.isAfter(hospedagem.getDataHoraEntradaPrevista()))
                return false;
        }
        return true;
    }

    public String toString() {
        return "Id = " + id +
               "  Quarto = " + numeroDoQuarto +
               "  Preço da diária = " + Util.formatarMoeda(precoDaDiaria);
    }

    public int getId() {
        return id;
    }
    public int getNumeroDoQuarto() {
        return numeroDoQuarto;
    }
    public double getPrecoDaDiaria() {
        return precoDaDiaria;
    }
    public List<Hospedagem> getHospedagens() {
        return hospedagens;
    }

    private void setId(int id) {
        this.id = id;
    }
    public void setNumeroDoQuarto(int numeroDoQuarto) {
        this.numeroDoQuarto = numeroDoQuarto;
    }
    public void setPrecoDaDiaria(double precoDaDiaria) {
        this.precoDaDiaria = precoDaDiaria;
    }
    public void setHospedagens(List<Hospedagem> hospedagens) {
        this.hospedagens = hospedagens;
    }
}
