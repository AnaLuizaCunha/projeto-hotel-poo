package com.analuizacunha.projeto;

import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Consumo;
import com.analuizacunha.projeto.model.Fatura;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.model.Produto;
import com.analuizacunha.projeto.service.AcomodacaoService;
import com.analuizacunha.projeto.service.ClienteService;
import com.analuizacunha.projeto.service.ConsumoService;
import com.analuizacunha.projeto.service.FaturaService;
import com.analuizacunha.projeto.service.HospedagemService;
import com.analuizacunha.projeto.service.ProdutoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static com.analuizacunha.projeto.util.Util.strToLocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

// Roda o programa duas vezes, como se o usuário saísse e abrisse de novo.
class PersistenciaTest {

    private final InputStream entradaOriginal = System.in;
    private final PrintStream saidaOriginal = System.out;
    private final File arquivo = new File("dados.dat");

    @BeforeEach
    void preparar() {
        arquivo.delete();
        ZeradorDeDaos.zerarTodos();
    }

    @AfterEach
    void restaurar() {
        System.setIn(entradaOriginal);
        System.setOut(saidaOriginal);
        arquivo.delete();
    }

    private String executarPrograma(String entrada) {
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        // O Console do corejava lê um byte por caractere (ISO-8859-1).
        System.setIn(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.ISO_8859_1)));
        System.setOut(new PrintStream(saida));
        Principal.main(new String[0]);
        System.setOut(saidaOriginal);
        return saida.toString();
    }

    @Test
    void semArquivoOSistemaComecaVazio() {
        String saida = executarPrograma("8\n");

        assertTrue(saida.contains("Arquivo dados.dat não encontrado. Será criado."));
        assertTrue(new ClienteService().vazio());
    }

    @Test
    void sairSalvaEReabrirRecuperaDadosEContadores() {
        executarPrograma(
            "1\n" +
            "1\nMaria Silva\n11111111111\nRua A, 10\n" +
            "1\nJoão Souza\n22222222222\nRua C, 30\n" +
            "6\n" +
            "2\n1\n101\n200\n6\n" +
            "3\n1\nÁgua\n5\n6\n" +
            "8\n");

        ZeradorDeDaos.zerarTodos();
        executarPrograma("8\n");

        ClienteService clienteService = new ClienteService();
        assertEquals("João Souza", clienteService.recuperarPorCpf("22222222222").getNome());
        assertEquals(3, clienteService.cadastrar(new Cliente("Ana Lima", "33333333333", "Rua D")).getId());
        assertEquals(200, new AcomodacaoService().recuperarPorNumeroDoQuarto(101).getPrecoDaDiaria());
        assertEquals("Água", new ProdutoService().recuperar(1).getNome());
        assertEquals(2, new ProdutoService().cadastrar(new Produto("Cerveja", 12)).getId());
    }

    @Test
    void consumoFeitoPeloMenuContinuaLigadoAHospedagemEAoProdutoDepoisDeReabrir() {
        executarPrograma(
            "1\n1\nMaria Silva\n11111111111\nRua A, 10\n6\n" +
            "2\n1\n101\n200\n6\n" +
            "3\n1\nÁgua\n5\n6\n" +
            "4\n1\n11111111111\n20/11/2026 14:00:00\n25/11/2026 12:00:00\n101\n" +
            "2\n11111111111\n1\n6\n" +
            "5\n1\n11111111111\n1\n1\n2\n5\n" +
            "8\n");

        ZeradorDeDaos.zerarTodos();
        executarPrograma("8\n");

        Consumo consumo = new ConsumoService().recuperar(1);
        Hospedagem hospedagem = new HospedagemService().recuperar(1);
        Produto agua = new ProdutoService().recuperar(1);
        assertEquals(2, consumo.getQuantidade());
        assertSame(hospedagem, consumo.getHospedagem());
        assertSame(agua, consumo.getProduto());
        assertSame(consumo, hospedagem.getConsumos().get(0));
        assertSame(consumo, agua.getConsumos().get(0));
    }

    @Test
    void faturaEmitidaPeloMenuContinuaLigadaAHospedagemDepoisDeReabrir() {
        executarPrograma(
            "1\n1\nMaria Silva\n11111111111\nRua A, 10\n6\n" +
            "2\n1\n101\n200\n6\n" +
            "4\n1\n11111111111\n20/11/2026 14:00:00\n25/11/2026 12:00:00\n101\n" +
            "2\n11111111111\n1\n6\n" +
            "6\n1\n11111111111\n1\n4\n" +
            "8\n");

        ZeradorDeDaos.zerarTodos();
        executarPrograma("8\n");

        Fatura fatura = new FaturaService().recuperar(1);
        Hospedagem hospedagem = new HospedagemService().recuperar(1);
        assertEquals(1000, fatura.getValorPago());
        assertSame(hospedagem, fatura.getHospedagem());
        assertSame(fatura, hospedagem.getFatura());
        assertEquals("Encerrada", hospedagem.getSituacao());
    }

    @Test
    void reservaFeitaPeloMenuContinuaLigadaAoClienteEAoQuartoDepoisDeReabrir() {
        executarPrograma(
            "1\n1\nMaria Silva\n11111111111\nRua A, 10\n6\n" +
            "2\n1\n101\n200\n6\n" +
            "4\n1\n11111111111\n20/11/2026 14:00:00\n25/11/2026 12:00:00\n101\n6\n" +
            "8\n");

        ZeradorDeDaos.zerarTodos();
        executarPrograma("8\n");

        Hospedagem hospedagem = new HospedagemService().recuperar(1);
        Cliente maria = new ClienteService().recuperarPorCpf("11111111111");
        Acomodacao quarto101 = new AcomodacaoService().recuperarPorNumeroDoQuarto(101);
        assertSame(maria, hospedagem.getCliente());
        assertSame(quarto101, hospedagem.getAcomodacao());
        assertSame(hospedagem, maria.getHospedagens().get(0));
        assertSame(hospedagem, quarto101.getHospedagens().get(0));
        assertEquals(2, new HospedagemService().cadastrar(new Hospedagem(
            strToLocalDateTime("25/11/2026 14:00:00"), strToLocalDateTime("26/11/2026 12:00:00"),
            maria, quarto101)).getId());
    }
}
