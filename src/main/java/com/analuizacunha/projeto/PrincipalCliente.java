package com.analuizacunha.projeto;

import com.analuizacunha.projeto.exception.ClienteComHospedagensException;
import com.analuizacunha.projeto.exception.CpfJaCadastradoException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.service.ClienteService;
import corejava.Console;

public class PrincipalCliente {
    public static void principal() {

        ClienteService clienteService = new ClienteService();

        String nome;
        String cpf;
        String endereco;
        Cliente umCliente;

        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Cadastrar um cliente");
            System.out.println("2. Alterar um cliente");
            System.out.println("3. Remover um cliente");
            System.out.println("4. Listar relacao de clientes");
            System.out.println("5. Buscar um cliente por CPF");
            System.out.println("6. Voltar");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 6:");

            switch (opcao) {
                case 1 -> {    // Cadastrar
                    nome = Console.readLine('\n' + "Digite o nome do cliente: ");
                    cpf = Console.readLine("Digite o CPF do cliente: ").trim();
                    endereco = Console.readLine("Digite o endereco do cliente: ");

                    Cliente cliente = new Cliente(nome, cpf, endereco);
                    try {
                        umCliente = clienteService.cadastrar(cliente);
                        System.out.println("Cliente com id = " + umCliente.getId() +
                            " cadastrado com sucesso!");
                    } catch (CpfJaCadastradoException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 2 -> {    // Alterar
                    int id = Console.readInt('\n' +
                        "Digite o id do cliente que você deseja alterar: ");
                    try {
                        umCliente = clienteService.recuperar(id);

                        System.out.println('\n' + "O que você deseja alterar?");
                        System.out.println('\n' + "1. Nome");
                        System.out.println("2. Endereço");

                        int opcaoAlteracao = Console.readInt('\n' + "Digite 1 ou 2:");

                        switch (opcaoAlteracao) {
                            case 1 -> {
                                String novoNome = Console.readLine("Digite o novo nome: ");
                                umCliente.setNome(novoNome);
                                System.out.println('\n' + "Alteração de nome efetuada com sucesso!");
                            }
                            case 2 -> {
                                String novoEndereco = Console.readLine("Digite o novo endereço: ");
                                umCliente.setEndereco(novoEndereco);
                                System.out.println('\n' + "Alteração de endereço efetuada com sucesso!");
                            }
                            default -> System.out.println('\n' + "Opção inválida!");
                        }
                    } catch (EntidadeNaoEncontradaException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 3 -> {    // Remover
                    int id = Console.readInt('\n' +
                        "Digite o id do cliente que você deseja remover: ");
                    try {
                        clienteService.remover(id);
                        System.out.println('\n' + "Cliente removido com sucesso!");
                    } catch (EntidadeNaoEncontradaException |
                             ClienteComHospedagensException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case 4 -> {    // Listar tudo
                    if (clienteService.vazio())
                        System.out.println('\n' + "Não há clientes cadastrados.");
                    else {
                        for (Cliente cliente : clienteService.recuperarTodos()) {
                            System.out.println(cliente);
                        }
                    }
                }
                case 5 -> {    // Buscar por CPF
                    cpf = Console.readLine('\n' + "Digite o CPF do cliente: ").trim();
                    try {
                        umCliente = clienteService.recuperarPorCpf(cpf);
                        System.out.println(umCliente);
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
