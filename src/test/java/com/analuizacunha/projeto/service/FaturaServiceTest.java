package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.ZeradorDeDaos;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Consumo;
import com.analuizacunha.projeto.model.Fatura;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.model.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static com.analuizacunha.projeto.util.Util.strToLocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class FaturaServiceTest {

    private FaturaService faturaService;
    private HospedagemService hospedagemService;
    private ConsumoService consumoService;
    private Cliente maria;
    private Acomodacao quarto101;

    @BeforeEach
    void preparar() {
        ZeradorDeDaos.zerarTodos();
        faturaService = new FaturaService();
        hospedagemService = new HospedagemService();
        consumoService = new ConsumoService();
        maria = new ClienteService().cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));
        quarto101 = new AcomodacaoService().cadastrar(new Acomodacao(101, 200));
    }

    private Hospedagem reservarEEntrar(LocalDateTime entrada, LocalDateTime saida) {
        Hospedagem hospedagem = hospedagemService.cadastrar(new Hospedagem(entrada, saida, maria, quarto101));
        hospedagemService.registrarEntrada(hospedagem.getId());
        return hospedagem;
    }

    // 5 diárias x R$ 200,00 + 2 x R$ 5,00 + 1 x R$ 12,00 = R$ 1.022,00
    @Test
    void faturaCobraAsDiariasPrevistasMaisOsConsumos() {
        Hospedagem hospedagem = reservarEEntrar(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"));
        ProdutoService produtoService = new ProdutoService();
        Produto agua = produtoService.cadastrar(new Produto("Água", 5));
        Produto cerveja = produtoService.cadastrar(new Produto("Cerveja", 12));
        consumoService.cadastrar(new Consumo(2, hospedagem, agua));
        consumoService.cadastrar(new Consumo(1, hospedagem, cerveja));

        Fatura fatura = faturaService.fecharConta(1);

        assertEquals(1022, fatura.getValorPago());
    }

    @Test
    void diariasContamOsDiasDeCalendarioPrevistos() {
        Hospedagem cincoDias = reservarEEntrar(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"));
        Hospedagem umDia = hospedagemService.cadastrar(new Hospedagem(
            strToLocalDateTime("25/11/2026 14:00:00"), strToLocalDateTime("26/11/2026 12:00:00"),
            maria, quarto101));

        assertEquals(5, cincoDias.calcularQuantidadeDeDiarias());
        assertEquals(1, umDia.calcularQuantidadeDeDiarias());
    }

    @Test
    void hospedagemNoMesmoDiaCobraUmaDiaria() {
        reservarEEntrar(strToLocalDateTime("20/11/2026 08:00:00"), strToLocalDateTime("20/11/2026 20:00:00"));

        assertEquals(200, faturaService.fecharConta(1).getValorPago());
    }

    @Test
    void fecharContaRegistraASaidaEEncerraAHospedagem() {
        Hospedagem hospedagem = reservarEEntrar(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"));
        LocalDateTime antes = LocalDateTime.now();

        Fatura fatura = faturaService.fecharConta(1);

        assertEquals("Encerrada", hospedagem.getSituacao());
        assertFalse(hospedagem.getDataHoraSaidaReal().isBefore(antes));
        assertSame(fatura, hospedagem.getFatura());
        assertSame(hospedagem, fatura.getHospedagem());
        assertEquals(1, fatura.getId());
    }

    @Test
    void fecharContaQueNaoEstaEmAndamentoEhRecusado() {
        Hospedagem reserva = hospedagemService.cadastrar(new Hospedagem(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"),
            maria, quarto101));

        assertThrows(HospedagemNaoEstaEmAndamentoException.class, () ->
            faturaService.fecharConta(1));
        assertNull(reserva.getDataHoraSaidaReal());
        assertNull(reserva.getFatura());
        assertTrue(faturaService.vazio());

        hospedagemService.registrarEntrada(1);
        faturaService.fecharConta(1);
        assertThrows(HospedagemNaoEstaEmAndamentoException.class, () ->
            faturaService.fecharConta(1));
        assertEquals(1, faturaService.recuperarTodos().size());
    }

    @Test
    void depoisDeFecharAContaNaoAceitaConsumoNemRemocaoDeConsumo() {
        Hospedagem hospedagem = reservarEEntrar(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"));
        Produto agua = new ProdutoService().cadastrar(new Produto("Água", 5));
        consumoService.cadastrar(new Consumo(1, hospedagem, agua));

        faturaService.fecharConta(1);

        assertThrows(HospedagemNaoEstaEmAndamentoException.class, () ->
            consumoService.cadastrar(new Consumo(1, hospedagem, agua)));
        assertThrows(HospedagemNaoEstaEmAndamentoException.class, () ->
            consumoService.remover(1));
        assertEquals(1, hospedagem.getConsumos().size());
    }

    // Previsto para sair daqui a 5 dias, mas fechou a conta agora: o quarto fica livre.
    @Test
    void quartoFicaLivreAPartirDaSaidaReal() {
        LocalDateTime agora = LocalDateTime.now();
        reservarEEntrar(agora.minusDays(1), agora.plusDays(5));
        AcomodacaoService acomodacaoService = new AcomodacaoService();

        assertTrue(acomodacaoService.recuperarAcomodacoesDisponiveis(
            agora.plusDays(1), agora.plusDays(3)).isEmpty());
        faturaService.fecharConta(1);

        assertEquals(1, acomodacaoService.recuperarAcomodacoesDisponiveis(
            agora.plusDays(1), agora.plusDays(3)).size());
    }

    // Previsto de 10 a 12/11, mas a conta só foi fechada hoje: o quarto não pode
    // ficar ocupado de volta no passado, a saída real só antecipa a liberação.
    @Test
    void fecharContaDepoisDaSaidaPrevistaNaoOcupaOQuartoAlemDoPrevisto() {
        reservarEEntrar(strToLocalDateTime("10/11/2026 14:00:00"), strToLocalDateTime("12/11/2026 12:00:00"));
        faturaService.fecharConta(1);

        assertEquals(1, new AcomodacaoService().recuperarAcomodacoesDisponiveis(
            strToLocalDateTime("15/11/2026 14:00:00"), strToLocalDateTime("17/11/2026 12:00:00")).size());
    }

    @Test
    void recuperarFaturasDeUmClientePeloCpf() {
        Cliente joao = new ClienteService().cadastrar(new Cliente("João Souza", "22222222222", "Rua C, 30"));
        reservarEEntrar(strToLocalDateTime("10/11/2026 14:00:00"), strToLocalDateTime("12/11/2026 12:00:00"));
        faturaService.fecharConta(1);
        Acomodacao quarto102 = new AcomodacaoService().cadastrar(new Acomodacao(102, 250));
        Hospedagem doJoao = hospedagemService.cadastrar(new Hospedagem(
            strToLocalDateTime("14/11/2026 14:00:00"), strToLocalDateTime("15/11/2026 12:00:00"),
            joao, quarto102));
        hospedagemService.registrarEntrada(doJoao.getId());
        faturaService.fecharConta(doJoao.getId());

        assertEquals(1, faturaService.recuperarFaturasDeUmCliente("11111111111").size());
        assertEquals(400, faturaService.recuperarFaturasDeUmCliente("11111111111").get(0).getValorPago());
        assertEquals("João Souza", faturaService.recuperar(2).getHospedagem().getCliente().getNome());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            faturaService.recuperarFaturasDeUmCliente("99999999999"));
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            faturaService.recuperar(99));
    }
}
