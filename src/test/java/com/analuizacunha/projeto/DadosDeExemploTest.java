package com.analuizacunha.projeto;

import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.service.AcomodacaoService;
import com.analuizacunha.projeto.service.ClienteService;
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
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DadosDeExemploTest {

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
        System.setIn(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.ISO_8859_1)));
        System.setOut(new PrintStream(saida));
        Principal.main(new String[0]);
        System.setOut(saidaOriginal);
        return saida.toString();
    }

    @Test
    void opcao7CarregaOsDadosDeExemploComDatasRelativasAHoje() {
        executarPrograma("7\n8\n");

        assertEquals(3, new ClienteService().recuperarTodos().size());
        assertEquals(4, new AcomodacaoService().recuperarTodos().size());
        assertEquals(4, new ProdutoService().recuperarTodos().size());
        assertEquals(450, new AcomodacaoService().recuperarPorNumeroDoQuarto(202).getPrecoDaDiaria());

        List<Hospedagem> hospedagens = new HospedagemService().recuperarTodos();
        assertEquals(3, hospedagens.size());
        assertEquals("Em andamento", hospedagens.get(0).getSituacao());
        assertEquals("Maria Silva", hospedagens.get(0).getCliente().getNome());
        assertEquals("Reservada", hospedagens.get(1).getSituacao());
        assertEquals("Reservada", hospedagens.get(2).getSituacao());
        assertEquals(LocalDate.now(), hospedagens.get(0).getDataHoraEntradaPrevista().toLocalDate());
        assertEquals(LocalDate.now().plusDays(10), hospedagens.get(2).getDataHoraEntradaPrevista().toLocalDate());
    }

    @Test
    void opcao7SoRodaComOSistemaVazio() {
        executarPrograma("7\n8\n");

        ZeradorDeDaos.zerarTodos();
        String saida = executarPrograma("7\n8\n");

        assertTrue(saida.contains("O sistema já possui dados."));
        assertEquals(3, new ClienteService().recuperarTodos().size());
    }
}
