package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.ZeradorDeDaos;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.exception.QuantidadeInvalidaException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Consumo;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.model.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.analuizacunha.projeto.util.Util.strToLocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ConsumoServiceTest {

    private ConsumoService consumoService;
    private HospedagemService hospedagemService;
    private Hospedagem hospedagem;
    private Produto agua;

    @BeforeEach
    void preparar() {
        ZeradorDeDaos.zerarTodos();
        consumoService = new ConsumoService();
        hospedagemService = new HospedagemService();
        Cliente maria = new ClienteService().cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));
        Acomodacao quarto101 = new AcomodacaoService().cadastrar(new Acomodacao(101, 200));
        hospedagem = hospedagemService.cadastrar(new Hospedagem(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"),
            maria, quarto101));
        agua = new ProdutoService().cadastrar(new Produto("Água", 5));
    }

    @Test
    void consumoEntraNasListasComOPrecoDoMomento() {
        hospedagemService.registrarEntrada(1);

        Consumo consumo = consumoService.cadastrar(new Consumo(2, hospedagem, agua));
        agua.setPreco(7);

        assertEquals(1, consumo.getId());
        assertSame(consumo, hospedagem.getConsumos().get(0));
        assertSame(consumo, agua.getConsumos().get(0));
        assertEquals(5, consumo.getPreco());
        assertEquals(10, consumo.calcularValor());
    }

    @Test
    void consumoEmReservaSemCheckInEhRecusado() {
        assertThrows(HospedagemNaoEstaEmAndamentoException.class, () ->
            consumoService.cadastrar(new Consumo(1, hospedagem, agua)));

        assertTrue(hospedagem.getConsumos().isEmpty());
        assertTrue(agua.getConsumos().isEmpty());
    }

    @Test
    void quantidadeZeroOuNegativaEhRecusadaSemGastarId() {
        hospedagemService.registrarEntrada(1);

        assertThrows(QuantidadeInvalidaException.class, () ->
            consumoService.cadastrar(new Consumo(0, hospedagem, agua)));
        assertThrows(QuantidadeInvalidaException.class, () ->
            consumoService.cadastrar(new Consumo(-2, hospedagem, agua)));

        assertTrue(hospedagem.getConsumos().isEmpty());
        assertEquals(1, consumoService.cadastrar(new Consumo(3, hospedagem, agua)).getId());
    }

    @Test
    void removerConsumoTiraDasDuasListas() {
        hospedagemService.registrarEntrada(1);
        consumoService.cadastrar(new Consumo(2, hospedagem, agua));
        consumoService.cadastrar(new Consumo(1, hospedagem, agua));

        consumoService.remover(1);

        assertEquals(1, hospedagem.getConsumos().size());
        assertEquals(2, hospedagem.getConsumos().get(0).getId());
        assertEquals(1, agua.getConsumos().size());
        assertEquals(1, consumoService.recuperarConsumosDeUmaHospedagem(1).size());
        assertEquals(1, consumoService.recuperarTodos().size());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            consumoService.recuperar(1));
    }

    @Test
    void removerConsumoDeHospedagemEncerradaEhRecusado() {
        hospedagemService.registrarEntrada(1);
        consumoService.cadastrar(new Consumo(2, hospedagem, agua));
        new FaturaService().fecharConta(1);

        assertThrows(HospedagemNaoEstaEmAndamentoException.class, () ->
            consumoService.remover(1));
        assertEquals(1, hospedagem.getConsumos().size());
        assertFalse(consumoService.vazio());
    }

    @Test
    void consumosDeHospedagemInexistenteLancaExcecao() {
        assertTrue(consumoService.vazio());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            consumoService.recuperarConsumosDeUmaHospedagem(99));
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            consumoService.remover(99));
    }
}
