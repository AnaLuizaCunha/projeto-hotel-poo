package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.ZeradorDeDaos;
import com.analuizacunha.projeto.exception.AcomodacaoComHospedagensException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.QuartoJaCadastradoException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Hospedagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.analuizacunha.projeto.util.Util.strToLocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class AcomodacaoServiceTest {

    private AcomodacaoService acomodacaoService;

    @BeforeEach
    void zerarDaos() {
        ZeradorDeDaos.zerarTodos();
        acomodacaoService = new AcomodacaoService();
    }

    @Test
    void cadastrarComNumeroRepetidoEhRecusadoSemGastarId() {
        acomodacaoService.cadastrar(new Acomodacao(101, 200));

        assertThrows(QuartoJaCadastradoException.class, () ->
            acomodacaoService.cadastrar(new Acomodacao(101, 300)));

        Acomodacao quarto102 = acomodacaoService.cadastrar(new Acomodacao(102, 250));
        assertEquals(2, quarto102.getId());
        assertEquals(250, acomodacaoService.recuperarPorNumeroDoQuarto(102).getPrecoDaDiaria());
    }

    @Test
    void alterarParaNumeroDeOutroQuartoEhRecusado() {
        acomodacaoService.cadastrar(new Acomodacao(101, 200));
        Acomodacao quarto102 = acomodacaoService.cadastrar(new Acomodacao(102, 250));

        assertThrows(QuartoJaCadastradoException.class, () ->
            acomodacaoService.alterarNumeroDoQuarto(quarto102, 101));
        assertEquals(102, quarto102.getNumeroDoQuarto());
    }

    @Test
    void alterarParaOProprioNumeroOuNumeroLivreEhPermitido() {
        Acomodacao quarto101 = acomodacaoService.cadastrar(new Acomodacao(101, 200));

        acomodacaoService.alterarNumeroDoQuarto(quarto101, 101);
        acomodacaoService.alterarNumeroDoQuarto(quarto101, 301);

        assertEquals(1, acomodacaoService.recuperarPorNumeroDoQuarto(301).getId());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            acomodacaoService.recuperarPorNumeroDoQuarto(101));
    }

    @Test
    void recuperarPorNumeroInexistenteLancaExcecao() {
        acomodacaoService.cadastrar(new Acomodacao(101, 200));

        assertThrows(EntidadeNaoEncontradaException.class, () ->
            acomodacaoService.recuperarPorNumeroDoQuarto(999));
    }

    @Test
    void removerAcomodacaoSemHospedagens() {
        acomodacaoService.cadastrar(new Acomodacao(101, 200));
        acomodacaoService.cadastrar(new Acomodacao(102, 250));

        acomodacaoService.remover(1);

        assertEquals(1, acomodacaoService.recuperarTodos().size());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            acomodacaoService.recuperar(1));
        acomodacaoService.remover(2);
        assertTrue(acomodacaoService.vazio());
    }

    @Test
    void removerAcomodacaoComHospedagensEhRecusado() {
        Acomodacao quarto101 = acomodacaoService.cadastrar(new Acomodacao(101, 200));
        Cliente maria = new ClienteService().cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));
        new HospedagemService().cadastrar(new Hospedagem(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"),
            maria, quarto101));

        assertThrows(AcomodacaoComHospedagensException.class, () ->
            acomodacaoService.remover(1));
        assertEquals(101, acomodacaoService.recuperar(1).getNumeroDoQuarto());
    }

    @Test
    void idInexistenteLancaExcecao() {
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            acomodacaoService.recuperar(99));
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            acomodacaoService.remover(99));
    }
}
