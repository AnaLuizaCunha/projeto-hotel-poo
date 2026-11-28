package com.analuizacunha.projeto;

import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.model.Consumo;
import com.analuizacunha.projeto.model.Fatura;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.service.FaturaService;
import com.analuizacunha.projeto.service.HospedagemService;
import com.analuizacunha.projeto.util.Util;
import corejava.Console;

import java.util.List;

public class PrincipalFatura {
    public static void principal() {

        FaturaService faturaService = new FaturaService();
        HospedagemService hospedagemService = new HospedagemService();

        String cpf;
        Fatura umaFatura;

        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Fechar a conta de uma hospedagem");
            System.out.println("2. Listar relação de faturas");
            System.out.println("3. Listar faturas de um cliente");
            System.out.println("4. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 4:");

            switch (opcao) {
                case 1 -> {    // Fechar conta
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ").trim();
                    try {
                        List<Hospedagem> emAndamento =
                            hospedagemService.recuperarHospedagensEmAndamentoDeUmCliente(cpf);
                        if (emAndamento.isEmpty()) {
                            System.out.println("Este cliente não possui hospedagens em andamento.");
                        }
                        else {
                            for (Hospedagem hospedagem : emAndamento) {
                                System.out.println(hospedagem);
                            }
                            int idHospedagem = Console.readInt('\n' +
                                "Digite o id da hospedagem que você deseja fechar: ");

                            boolean pertenceAoCliente = false;
                            for (Hospedagem hospedagem : emAndamento) {
                                if (hospedagem.getId() == idHospedagem)
                                    pertenceAoCliente = true;
                            }

                            if (!pertenceAoCliente)
                                System.out.println("Esta hospedagem não pertence ao cliente informado.");
                            else {
                                umaFatura = faturaService.fecharConta(idHospedagem);
                                Hospedagem hospedagem = umaFatura.getHospedagem();

                                System.out.println('\n' + "Diárias = " + hospedagem.calcularQuantidadeDeDiarias() +
                                    " x " + Util.formatarMoeda(hospedagem.getPrecoDaDiaria()) +
                                    " = " + Util.formatarMoeda(hospedagem.calcularValorDasDiarias()));
                                for (Consumo consumo : hospedagem.getConsumos()) {
                                    System.out.println(consumo);
                                }
                                System.out.println("Valor dos consumos = " +
                                    Util.formatarMoeda(hospedagem.calcularValorDosConsumos()));
                                System.out.println("Total = " + Util.formatarMoeda(umaFatura.getValorPago()));
                                System.out.println('\n' + "Fatura com id = " + umaFatura.getId() +
                                    " emitida com sucesso!");
                            }
                        }
                    } catch (EntidadeNaoEncontradaException |
                             HospedagemNaoEstaEmAndamentoException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 2 -> {    // Listar tudo
                    if (faturaService.vazio())
                        System.out.println('\n' + "Não há faturas emitidas.");
                    else {
                        for (Fatura fatura : faturaService.recuperarTodos()) {
                            System.out.println(fatura);
                        }
                    }
                }
                case 3 -> {    // Listar faturas de um cliente
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ").trim();
                    try {
                        List<Fatura> faturas = faturaService.recuperarFaturasDeUmCliente(cpf);
                        if (faturas.isEmpty()) {
                            System.out.println("Este cliente não possui faturas.");
                        }
                        else {
                            for (Fatura fatura : faturas) {
                                System.out.println(fatura);
                            }
                        }
                    } catch (EntidadeNaoEncontradaException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 4 ->    // Voltar
                    continua = false;
                default -> System.out.println('\n' + "Opção inválida!");
            }
        }
    }
}
