package com.analuizacunha.projeto;

import com.analuizacunha.projeto.exception.AcomodacaoIndisponivelException;
import com.analuizacunha.projeto.exception.DataInvalidaException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.exception.HospedagemNaoPodeSerCanceladaException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.service.AcomodacaoService;
import com.analuizacunha.projeto.service.ClienteService;
import com.analuizacunha.projeto.service.HospedagemService;
import com.analuizacunha.projeto.util.Util;
import corejava.Console;

import java.time.LocalDateTime;
import java.util.List;

public class PrincipalHospedagem {
    public static void principal() {

        HospedagemService hospedagemService = new HospedagemService();
        ClienteService clienteService = new ClienteService();
        AcomodacaoService acomodacaoService = new AcomodacaoService();

        String cpf;
        Hospedagem umaHospedagem;

        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Fazer uma reserva");
            System.out.println("2. Registrar a entrada de um cliente");
            System.out.println("3. Cancelar uma reserva");
            System.out.println("4. Listar relação de hospedagens");
            System.out.println("5. Listar hospedagens de um cliente");
            System.out.println("6. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 6:");

            switch (opcao) {
                case 1 -> {    // Fazer reserva
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ").trim();
                    try {
                        Cliente cliente = clienteService.recuperarPorCpf(cpf);
                        System.out.println(cliente);

                        String entrada = Console.readLine(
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
                            System.out.println('\n' + "Acomodações disponíveis:");
                            for (Acomodacao acomodacao : disponiveis) {
                                System.out.println(acomodacao);
                            }

                            int numeroDoQuarto = Console.readInt('\n' + "Digite o número do quarto: ");
                            Acomodacao acomodacaoEscolhida =
                                acomodacaoService.recuperarPorNumeroDoQuarto(numeroDoQuarto);

                            Hospedagem hospedagem = new Hospedagem(dataHoraEntrada, dataHoraSaida,
                                                                   cliente, acomodacaoEscolhida);
                            umaHospedagem = hospedagemService.cadastrar(hospedagem);
                            System.out.println("Reserva com id = " + umaHospedagem.getId() +
                                " cadastrada com sucesso!");
                        }
                    } catch (EntidadeNaoEncontradaException |
                             DataInvalidaException |
                             AcomodacaoIndisponivelException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 2 -> {    // Registrar entrada
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ").trim();
                    try {
                        List<Hospedagem> reservas = hospedagemService.recuperarReservasDeUmCliente(cpf);
                        if (reservas.isEmpty()) {
                            System.out.println("Este cliente não possui reservas.");
                        }
                        else {
                            for (Hospedagem hospedagem : reservas) {
                                System.out.println(hospedagem);
                            }
                            int id = Console.readInt('\n' + "Digite o id da hospedagem: ");

                            boolean pertenceAoCliente = false;
                            for (Hospedagem hospedagem : reservas) {
                                if (hospedagem.getId() == id)
                                    pertenceAoCliente = true;
                            }

                            if (!pertenceAoCliente)
                                System.out.println("Esta reserva não pertence ao cliente informado.");
                            else {
                                umaHospedagem = hospedagemService.registrarEntrada(id);
                                System.out.println("Entrada registrada em " +
                                    Util.localDateTimeToStr(umaHospedagem.getDataHoraEntradaReal()) + "!");
                            }
                        }
                    } catch (EntidadeNaoEncontradaException |
                             HospedagemNaoEstaEmAndamentoException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 3 -> {    // Cancelar reserva
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ").trim();
                    try {
                        List<Hospedagem> reservas = hospedagemService.recuperarReservasDeUmCliente(cpf);
                        if (reservas.isEmpty()) {
                            System.out.println("Este cliente não possui reservas.");
                        }
                        else {
                            for (Hospedagem hospedagem : reservas) {
                                System.out.println(hospedagem);
                            }
                            int id = Console.readInt('\n' + "Digite o id da reserva que você deseja cancelar: ");

                            boolean pertenceAoCliente = false;
                            for (Hospedagem hospedagem : reservas) {
                                if (hospedagem.getId() == id)
                                    pertenceAoCliente = true;
                            }

                            if (!pertenceAoCliente)
                                System.out.println("Esta reserva não pertence ao cliente informado.");
                            else {
                                hospedagemService.cancelar(id);
                                System.out.println("Reserva com id = " + id + " cancelada com sucesso!");
                            }
                        }
                    } catch (EntidadeNaoEncontradaException |
                             HospedagemNaoPodeSerCanceladaException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 4 -> {    // Listar tudo
                    if (hospedagemService.vazio())
                        System.out.println('\n' + "Não há hospedagens cadastradas.");
                    else {
                        for (Hospedagem hospedagem : hospedagemService.recuperarTodos()) {
                            System.out.println(hospedagem);
                        }
                    }
                }
                case 5 -> {    // Listar hospedagens de um cliente
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ").trim();
                    try {
                        List<Hospedagem> hospedagens = hospedagemService.recuperarHospedagensDeUmCliente(cpf);
                        if (hospedagens.isEmpty()) {
                            System.out.println("Este cliente não possui hospedagens.");
                        }
                        else {
                            for (Hospedagem hospedagem : hospedagens) {
                                System.out.println(hospedagem);
                            }
                        }
                    } catch (EntidadeNaoEncontradaException e) {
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
