package com.analuizacunha.projeto;

import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.exception.QuantidadeInvalidaException;
import com.analuizacunha.projeto.model.Consumo;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.model.Produto;
import com.analuizacunha.projeto.service.ConsumoService;
import com.analuizacunha.projeto.service.HospedagemService;
import com.analuizacunha.projeto.service.ProdutoService;
import corejava.Console;

import java.util.List;

public class PrincipalConsumo {
    public static void principal() {

        ConsumoService consumoService = new ConsumoService();
        HospedagemService hospedagemService = new HospedagemService();
        ProdutoService produtoService = new ProdutoService();

        String cpf;
        Consumo umConsumo;

        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Registrar um consumo");
            System.out.println("2. Remover um consumo");
            System.out.println("3. Listar relação de consumos");
            System.out.println("4. Listar consumos de uma hospedagem");
            System.out.println("5. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 5:");

            switch (opcao) {
                case 1 -> {    // Registrar consumo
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
                            int idHospedagem = Console.readInt('\n' + "Digite o id da hospedagem: ");

                            boolean pertenceAoCliente = false;
                            for (Hospedagem hospedagem : emAndamento) {
                                if (hospedagem.getId() == idHospedagem)
                                    pertenceAoCliente = true;
                            }

                            if (!pertenceAoCliente)
                                System.out.println("Esta hospedagem não pertence ao cliente informado.");
                            else {
                                Hospedagem hospedagem = hospedagemService.recuperar(idHospedagem);

                                System.out.println();
                                for (Produto produto : produtoService.recuperarTodos()) {
                                    System.out.println(produto);
                                }
                                int idProduto = Console.readInt('\n' + "Digite o id do produto: ");
                                Produto produto = produtoService.recuperar(idProduto);
                                int quantidade = Console.readInt("Digite a quantidade: ");

                                Consumo consumo = new Consumo(quantidade, hospedagem, produto);
                                umConsumo = consumoService.cadastrar(consumo);
                                System.out.println("Consumo com id = " + umConsumo.getId() +
                                    " cadastrado com sucesso!");
                            }
                        }
                    } catch (EntidadeNaoEncontradaException |
                             HospedagemNaoEstaEmAndamentoException |
                             QuantidadeInvalidaException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 2 -> {    // Remover
                    int id = Console.readInt('\n' +
                        "Digite o id do consumo que você deseja remover: ");
                    try {
                        consumoService.remover(id);
                        System.out.println('\n' + "Consumo removido com sucesso!");
                    } catch (EntidadeNaoEncontradaException |
                             HospedagemNaoEstaEmAndamentoException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 3 -> {    // Listar tudo
                    if (consumoService.vazio())
                        System.out.println('\n' + "Não há consumos cadastrados.");
                    else {
                        for (Consumo consumo : consumoService.recuperarTodos()) {
                            System.out.println(consumo);
                        }
                    }
                }
                case 4 -> {    // Listar consumos de uma hospedagem
                    int idHospedagem = Console.readInt('\n' + "Digite o id da hospedagem: ");
                    try {
                        List<Consumo> consumos = consumoService.recuperarConsumosDeUmaHospedagem(idHospedagem);
                        if (consumos.isEmpty()) {
                            System.out.println("Esta hospedagem não possui consumos.");
                        }
                        else {
                            for (Consumo consumo : consumos) {
                                System.out.println(consumo);
                            }
                        }
                    } catch (EntidadeNaoEncontradaException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 5 ->    // Voltar
                    continua = false;
                default -> System.out.println('\n' + "Opção inválida!");
            }
        }
    }
}
