package com.analuizacunha.projeto;

import com.analuizacunha.projeto.exception.AcomodacaoComHospedagensException;
import com.analuizacunha.projeto.exception.DataInvalidaException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.QuartoJaCadastradoException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.service.AcomodacaoService;
import com.analuizacunha.projeto.util.Util;
import corejava.Console;

import java.time.LocalDateTime;
import java.util.List;

public class PrincipalAcomodacao {
    public static void principal() {

        AcomodacaoService acomodacaoService = new AcomodacaoService();

        int numeroDoQuarto;
        double precoDaDiaria;
        Acomodacao umaAcomodacao;

        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Cadastrar uma acomodação");
            System.out.println("2. Alterar uma acomodação");
            System.out.println("3. Remover uma acomodação");
            System.out.println("4. Listar relação de acomodações");
            System.out.println("5. Listar acomodações disponíveis num período");
            System.out.println("6. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 6:");

            switch (opcao) {
                case 1 -> {    // Cadastrar
                    numeroDoQuarto = Console.readInt('\n' + "Digite o número do quarto: ");
                    precoDaDiaria = Console.readDouble("Digite o preço da diária: ");

                    Acomodacao acomodacao = new Acomodacao(numeroDoQuarto, precoDaDiaria);
                    try {
                        umaAcomodacao = acomodacaoService.cadastrar(acomodacao);
                        System.out.println("Acomodação com id = " + umaAcomodacao.getId() +
                            " cadastrada com sucesso!");
                    } catch (QuartoJaCadastradoException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 2 -> {    // Alterar
                    int id = Console.readInt('\n' +
                        "Digite o id da acomodação que você deseja alterar: ");
                    try {
                        umaAcomodacao = acomodacaoService.recuperar(id);

                        System.out.println('\n' + "O que você deseja alterar?");
                        System.out.println('\n' + "1. Número do quarto");
                        System.out.println("2. Preço da diária");

                        int opcaoAlteracao = Console.readInt('\n' + "Digite 1 ou 2:");

                        switch (opcaoAlteracao) {
                            case 1 -> {
                                int novoNumero = Console.readInt("Digite o novo número do quarto: ");
                                acomodacaoService.alterarNumeroDoQuarto(umaAcomodacao, novoNumero);
                                System.out.println('\n' + "Alteração de número do quarto efetuada com sucesso!");
                            }
                            case 2 -> {
                                double novoPreco = Console.readDouble("Digite o novo preço da diária: ");
                                umaAcomodacao.setPrecoDaDiaria(novoPreco);
                                System.out.println('\n' + "Alteração de preço da diária efetuada com sucesso!");
                            }
                            default -> System.out.println('\n' + "Opção inválida!");
                        }
                    } catch (EntidadeNaoEncontradaException |
                             QuartoJaCadastradoException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 3 -> {    // Remover
                    int id = Console.readInt('\n' +
                        "Digite o id da acomodação que você deseja remover: ");
                    try {
                        acomodacaoService.remover(id);
                        System.out.println('\n' + "Acomodação removida com sucesso!");
                    } catch (EntidadeNaoEncontradaException |
                             AcomodacaoComHospedagensException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 4 -> {    // Listar tudo
                    if (acomodacaoService.vazio())
                        System.out.println('\n' + "Não há acomodações cadastradas.");
                    else {
                        for (Acomodacao acomodacao : acomodacaoService.recuperarTodos()) {
                            System.out.println(acomodacao);
                        }
                    }
                }
                case 5 -> {    // Listar disponíveis num período
                    try {
                        String entrada = Console.readLine('\n' +
                            "Digite a data e hora de entrada prevista (DD/MM/AAAA HH:MM:SS): ");
                        LocalDateTime dataHoraEntrada = Util.strToLocalDateTime(entrada);
                        String saida = Console.readLine(
                            "Digite a data e hora de saída prevista (DD/MM/AAAA HH:MM:SS): ");
                        LocalDateTime dataHoraSaida = Util.strToLocalDateTime(saida);

                        List<Acomodacao> disponiveis =
                            acomodacaoService.recuperarAcomodacoesDisponiveis(dataHoraEntrada, dataHoraSaida);
                        if (disponiveis.isEmpty()) {
                            System.out.println('\n' + "Não há acomodações disponíveis nesse período.");
                        }
                        else {
                            for (Acomodacao acomodacao : disponiveis) {
                                System.out.println(acomodacao);
                            }
                        }
                    } catch (DataInvalidaException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 6 ->    // Voltar
                    continua = false;
                default -> System.out.println('\n' + "Opção inválida!");
            }
        }
    }
}
