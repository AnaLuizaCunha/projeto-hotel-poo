package com.analuizacunha.projeto;

import com.analuizacunha.projeto.dao.AcomodacaoDao;
import com.analuizacunha.projeto.dao.ClienteDao;
import com.analuizacunha.projeto.dao.ConsumoDao;
import com.analuizacunha.projeto.dao.FaturaDao;
import com.analuizacunha.projeto.dao.HospedagemDao;
import com.analuizacunha.projeto.dao.ProdutoDao;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Consumo;
import com.analuizacunha.projeto.model.Fatura;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.model.Produto;
import com.analuizacunha.projeto.service.AcomodacaoService;
import com.analuizacunha.projeto.service.ClienteService;
import com.analuizacunha.projeto.service.HospedagemService;
import com.analuizacunha.projeto.service.ProdutoService;
import com.analuizacunha.projeto.util.FabricaDeDaos;
import corejava.Console;

import java.io.*;
import java.time.LocalDate;
import java.util.Map;

public class Principal {
    public static void main(String[] args) {

        recuperarDados();

        boolean continua = true;
        while (continua) {
            System.out.println('\n' + "========================================================");
            System.out.println('\n' + "O que você deseja fazer?");
            System.out.println('\n' + "1. Tratar Clientes");
            System.out.println("2. Tratar Acomodaçoes");
            System.out.println("3. Tratar Produtos");
            System.out.println("4. Tratar Hospedagens");
            System.out.println("5. Tratar Consumos");
            System.out.println("6. Tratar Faturas");
            System.out.println("7. Carregar dados de exemplo");
            System.out.println("8. Sair");

            int opcao = Console.readInt('\n' + "Digite um número entre 1 e 8:");

            System.out.println();

            switch (opcao) {
                case 1 -> {    // Tratar Clientes
                    PrincipalCliente.principal();
                }
                case 2 -> {    // Tratar Acomodações
                    PrincipalAcomodacao.principal();
                }
                case 3 -> {    // Tratar Produtos
                    PrincipalProduto.principal();
                }
                case 4 -> {    // Tratar Hospedagens
                    PrincipalHospedagem.principal();
                }
                case 5 -> {    // Tratar Consumos
                    PrincipalConsumo.principal();
                }
                case 6 -> {    // Tratar Faturas
                    PrincipalFatura.principal();
                }
                case 7 -> {    // Carregar dados de exemplo
                    carregarDadosDeExemplo();
                }
                case 8 -> {    // Sair
                    salvarDados();
                    continua = false;
                }

                default -> System.out.println('\n' + "Opção inválida!");
            }
        }
    }

    // As datas são relativas ao dia de hoje para servirem em qualquer dia.
    private static void carregarDadosDeExemplo() {
        ClienteService clienteService = new ClienteService();
        AcomodacaoService acomodacaoService = new AcomodacaoService();
        ProdutoService produtoService = new ProdutoService();
        HospedagemService hospedagemService = new HospedagemService();

        if (clienteService.vazio() && acomodacaoService.vazio() &&
                produtoService.vazio() && hospedagemService.vazio()) {
            Cliente maria = clienteService.cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));
            Cliente joao = clienteService.cadastrar(new Cliente("João Souza", "22222222222", "Rua C, 30"));
            Cliente ana = clienteService.cadastrar(new Cliente("Ana Lima", "33333333333", "Rua D, 40"));

            Acomodacao quarto101 = acomodacaoService.cadastrar(new Acomodacao(101, 200));
            Acomodacao quarto102 = acomodacaoService.cadastrar(new Acomodacao(102, 250));
            Acomodacao quarto201 = acomodacaoService.cadastrar(new Acomodacao(201, 400));
            acomodacaoService.cadastrar(new Acomodacao(202, 450));

            produtoService.cadastrar(new Produto("Água", 5));
            produtoService.cadastrar(new Produto("Refrigerante", 8));
            produtoService.cadastrar(new Produto("Cerveja", 12));
            produtoService.cadastrar(new Produto("Chocolate", 10));

            LocalDate hoje = LocalDate.now();

            Hospedagem hospedagemDaMaria = hospedagemService.cadastrar(new Hospedagem(
                    hoje.atTime(14, 0), hoje.plusDays(3).atTime(12, 0), maria, quarto101));
            hospedagemService.registrarEntrada(hospedagemDaMaria.getId());

            hospedagemService.cadastrar(new Hospedagem(
                    hoje.atTime(14, 0), hoje.plusDays(2).atTime(12, 0), joao, quarto102));

            hospedagemService.cadastrar(new Hospedagem(
                    hoje.plusDays(10).atTime(14, 0), hoje.plusDays(13).atTime(12, 0), ana, quarto201));

            System.out.println('\n' + "Dados de exemplo carregados com sucesso!");
            System.out.println('\n' + "Hospedagens:");
            for (Hospedagem hospedagem : hospedagemService.recuperarTodos()) {
                System.out.println(hospedagem);
            }
        }
        else {
            System.out.println('\n' + "O sistema já possui dados. Apague o arquivo dados.dat " +
                    "e reinicie para carregar os dados de exemplo.");
        }
    }

    private static void recuperarDados() {
        try {
            FileInputStream fis = new FileInputStream("dados.dat");
            ObjectInputStream ois = new ObjectInputStream(fis);

            Map<Integer, Cliente> mapDeClientes = (Map<Integer, Cliente>) ois.readObject();
            int contadorDeClientes = ois.readInt();
            ClienteDao clienteDao = FabricaDeDaos.getDao(ClienteDao.class);
            clienteDao.setMap(mapDeClientes);
            clienteDao.setContador(contadorDeClientes);

            Map<Integer, Acomodacao> mapDeAcomodacoes = (Map<Integer, Acomodacao>) ois.readObject();
            int contadorDeAcomodacoes = ois.readInt();
            AcomodacaoDao acomodacaoDao = FabricaDeDaos.getDao(AcomodacaoDao.class);
            acomodacaoDao.setMap(mapDeAcomodacoes);
            acomodacaoDao.setContador(contadorDeAcomodacoes);

            Map<Integer, Produto> mapDeProdutos = (Map<Integer, Produto>) ois.readObject();
            int contadorDeProdutos = ois.readInt();
            ProdutoDao produtoDao = FabricaDeDaos.getDao(ProdutoDao.class);
            produtoDao.setMap(mapDeProdutos);
            produtoDao.setContador(contadorDeProdutos);

            Map<Integer, Hospedagem> mapDeHospedagens = (Map<Integer, Hospedagem>) ois.readObject();
            int contadorDeHospedagens = ois.readInt();
            HospedagemDao hospedagemDao = FabricaDeDaos.getDao(HospedagemDao.class);
            hospedagemDao.setMap(mapDeHospedagens);
            hospedagemDao.setContador(contadorDeHospedagens);

            Map<Integer, Consumo> mapDeConsumos = (Map<Integer, Consumo>) ois.readObject();
            int contadorDeConsumos = ois.readInt();
            ConsumoDao consumoDao = FabricaDeDaos.getDao(ConsumoDao.class);
            consumoDao.setMap(mapDeConsumos);
            consumoDao.setContador(contadorDeConsumos);

            Map<Integer, Fatura> mapDeFaturas = (Map<Integer, Fatura>) ois.readObject();
            int contadorDeFaturas = ois.readInt();
            FaturaDao faturaDao = FabricaDeDaos.getDao(FaturaDao.class);
            faturaDao.setMap(mapDeFaturas);
            faturaDao.setContador(contadorDeFaturas);

            ois.close();
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo dados.dat não encontrado. Será criado.");
        } catch (InvalidClassException | EOFException e) {
            // O arquivo foi gravado por uma versão anterior das classes.
            System.out.println("Arquivo dados.dat incompatível. Apague o arquivo e reinicie o programa.");
            System.exit(0);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private static void salvarDados() {
        try {
            FileOutputStream fos = new FileOutputStream("dados.dat");
            ObjectOutputStream oos = new ObjectOutputStream(fos);

            ClienteDao clienteDao = FabricaDeDaos.getDao(ClienteDao.class);
            Map<Integer, Cliente> mapDeClientes = clienteDao.getMap();
            int contadorDeClientes = clienteDao.getContador();
            oos.writeObject(mapDeClientes);
            oos.writeInt(contadorDeClientes);

            AcomodacaoDao acomodacaoDao = FabricaDeDaos.getDao(AcomodacaoDao.class);
            Map<Integer, Acomodacao> mapDeAcomodacoes = acomodacaoDao.getMap();
            int contadorDeAcomodacoes = acomodacaoDao.getContador();
            oos.writeObject(mapDeAcomodacoes);
            oos.writeInt(contadorDeAcomodacoes);

            ProdutoDao produtoDao = FabricaDeDaos.getDao(ProdutoDao.class);
            Map<Integer, Produto> mapDeProdutos = produtoDao.getMap();
            int contadorDeProdutos = produtoDao.getContador();
            oos.writeObject(mapDeProdutos);
            oos.writeInt(contadorDeProdutos);

            HospedagemDao hospedagemDao = FabricaDeDaos.getDao(HospedagemDao.class);
            Map<Integer, Hospedagem> mapDeHospedagens = hospedagemDao.getMap();
            int contadorDeHospedagens = hospedagemDao.getContador();
            oos.writeObject(mapDeHospedagens);
            oos.writeInt(contadorDeHospedagens);

            ConsumoDao consumoDao = FabricaDeDaos.getDao(ConsumoDao.class);
            Map<Integer, Consumo> mapDeConsumos = consumoDao.getMap();
            int contadorDeConsumos = consumoDao.getContador();
            oos.writeObject(mapDeConsumos);
            oos.writeInt(contadorDeConsumos);

            FaturaDao faturaDao = FabricaDeDaos.getDao(FaturaDao.class);
            Map<Integer, Fatura> mapDeFaturas = faturaDao.getMap();
            int contadorDeFaturas = faturaDao.getContador();
            oos.writeObject(mapDeFaturas);
            oos.writeInt(contadorDeFaturas);

            oos.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
