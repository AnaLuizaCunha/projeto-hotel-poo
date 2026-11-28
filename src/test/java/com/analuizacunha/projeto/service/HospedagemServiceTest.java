package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.ZeradorDeDaos;
import com.analuizacunha.projeto.exception.AcomodacaoIndisponivelException;
import com.analuizacunha.projeto.exception.DataInvalidaException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.exception.HospedagemNaoPodeSerCanceladaException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Hospedagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.analuizacunha.projeto.util.Util.strToLocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class HospedagemServiceTest {

    private HospedagemService hospedagemService;
    private AcomodacaoService acomodacaoService;
    private Cliente maria;
    private Acomodacao quarto101;

    @BeforeEach
    void preparar() {
        ZeradorDeDaos.zerarTodos();
        hospedagemService = new HospedagemService();
        acomodacaoService = new AcomodacaoService();
        maria = new ClienteService().cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));
        quarto101 = acomodacaoService.cadastrar(new Acomodacao(101, 200));
    }

    private Hospedagem reservar(Cliente cliente, Acomodacao acomodacao, String entrada, String saida) {
        LocalDateTime dataHoraEntrada = strToLocalDateTime(entrada);
        LocalDateTime dataHoraSaida = strToLocalDateTime(saida);
        return hospedagemService.cadastrar(new Hospedagem(dataHoraEntrada, dataHoraSaida, cliente, acomodacao));
    }

    @Test
    void reservaEntraNasListasDoClienteEDaAcomodacaoComOPrecoDoMomento() {
        Hospedagem hospedagem = reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");
        quarto101.setPrecoDaDiaria(300);

        assertEquals(1, hospedagem.getId());
        assertEquals("Reservada", hospedagem.getSituacao());
        assertSame(hospedagem, maria.getHospedagens().get(0));
        assertSame(hospedagem, quarto101.getHospedagens().get(0));
        assertEquals(200, hospedagem.getPrecoDaDiaria());
    }

    @Test
    void saidaPrevistaQueNaoEhDepoisDaEntradaEhRecusada() {
        assertThrows(DataInvalidaException.class, () ->
            reservar(maria, quarto101, "20/11/2026 14:00:00", "18/11/2026 12:00:00"));
        assertThrows(DataInvalidaException.class, () ->
            reservar(maria, quarto101, "20/11/2026 14:00:00", "20/11/2026 14:00:00"));

        assertTrue(maria.getHospedagens().isEmpty());
        assertTrue(quarto101.getHospedagens().isEmpty());
        assertEquals(1, reservar(maria, quarto101, "20/11/2026 14:00:00", "21/11/2026 12:00:00").getId());
    }

    @Test
    void quartoOcupadoNoPeriodoEhRecusadoMasPeriodoEncostadoEhPermitido() {
        reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");

        assertThrows(AcomodacaoIndisponivelException.class, () ->
            reservar(maria, quarto101, "23/11/2026 14:00:00", "27/11/2026 12:00:00"));
        assertThrows(AcomodacaoIndisponivelException.class, () ->
            reservar(maria, quarto101, "18/11/2026 14:00:00", "21/11/2026 12:00:00"));
        assertThrows(AcomodacaoIndisponivelException.class, () ->
            reservar(maria, quarto101, "21/11/2026 14:00:00", "22/11/2026 12:00:00"));
        assertEquals(1, quarto101.getHospedagens().size());
        assertEquals(1, maria.getHospedagens().size());

        assertEquals(2, reservar(maria, quarto101, "25/11/2026 12:00:00", "27/11/2026 12:00:00").getId());
        reservar(maria, quarto101, "18/11/2026 14:00:00", "20/11/2026 14:00:00");
        assertEquals(3, quarto101.getHospedagens().size());
    }

    @Test
    void listaDeDisponiveisMostraSoOsQuartosLivresNoPeriodo() {
        acomodacaoService.cadastrar(new Acomodacao(102, 250));
        reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");

        List<Acomodacao> durante = acomodacaoService.recuperarAcomodacoesDisponiveis(
            strToLocalDateTime("22/11/2026 14:00:00"), strToLocalDateTime("24/11/2026 12:00:00"));
        List<Acomodacao> depois = acomodacaoService.recuperarAcomodacoesDisponiveis(
            strToLocalDateTime("25/11/2026 14:00:00"), strToLocalDateTime("27/11/2026 12:00:00"));

        assertEquals(1, durante.size());
        assertEquals(102, durante.get(0).getNumeroDoQuarto());
        assertEquals(2, depois.size());
        assertThrows(DataInvalidaException.class, () ->
            acomodacaoService.recuperarAcomodacoesDisponiveis(
                strToLocalDateTime("27/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00")));
    }

    @Test
    void recuperarHospedagensDeUmClientePeloCpf() {
        Cliente joao = new ClienteService().cadastrar(new Cliente("João Souza", "22222222222", "Rua C, 30"));
        Acomodacao quarto102 = acomodacaoService.cadastrar(new Acomodacao(102, 250));
        reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");
        reservar(joao, quarto102, "20/11/2026 14:00:00", "22/11/2026 12:00:00");
        reservar(maria, quarto102, "23/11/2026 14:00:00", "25/11/2026 12:00:00");

        List<Hospedagem> hospedagensDaMaria = hospedagemService.recuperarHospedagensDeUmCliente("11111111111");

        assertEquals(2, hospedagensDaMaria.size());
        assertEquals(3, hospedagensDaMaria.get(1).getId());
        assertEquals(3, hospedagemService.recuperarTodos().size());
        assertEquals("João Souza", hospedagemService.recuperar(2).getCliente().getNome());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            hospedagemService.recuperarHospedagensDeUmCliente("99999999999"));
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            hospedagemService.recuperar(99));
    }

    @Test
    void vazioQuandoNaoHaHospedagens() {
        assertTrue(hospedagemService.vazio());
        reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");
        assertFalse(hospedagemService.vazio());
    }

    @Test
    void registrarEntradaPoeAHospedagemEmAndamentoUmaVezSo() {
        Hospedagem hospedagem = reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");
        LocalDateTime antes = LocalDateTime.now();

        hospedagemService.registrarEntrada(1);

        assertEquals("Em andamento", hospedagem.getSituacao());
        assertFalse(hospedagem.getDataHoraEntradaReal().isBefore(antes));
        assertThrows(HospedagemNaoEstaEmAndamentoException.class, () ->
            hospedagemService.registrarEntrada(1));
    }

    @Test
    void cancelarReservaTiraDasListasELiberaOQuarto() {
        reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");

        hospedagemService.cancelar(1);

        assertTrue(maria.getHospedagens().isEmpty());
        assertTrue(quarto101.getHospedagens().isEmpty());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            hospedagemService.recuperar(1));
        reservar(maria, quarto101, "21/11/2026 14:00:00", "24/11/2026 12:00:00");
    }

    @Test
    void cancelarDepoisDoCheckInEhRecusado() {
        reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");
        hospedagemService.registrarEntrada(1);

        assertThrows(HospedagemNaoPodeSerCanceladaException.class, () ->
            hospedagemService.cancelar(1));
        assertEquals(1, maria.getHospedagens().size());
        assertEquals("Em andamento", hospedagemService.recuperar(1).getSituacao());
    }

    @Test
    void reservasEHospedagensEmAndamentoDeUmCliente() {
        Acomodacao quarto102 = acomodacaoService.cadastrar(new Acomodacao(102, 250));
        Hospedagem encerrada = reservar(maria, quarto101, "10/11/2026 14:00:00", "12/11/2026 12:00:00");
        reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");
        reservar(maria, quarto102, "20/11/2026 14:00:00", "25/11/2026 12:00:00");
        hospedagemService.registrarEntrada(1);
        encerrada.setDataHoraSaidaReal(strToLocalDateTime("12/11/2026 11:00:00"));
        hospedagemService.registrarEntrada(3);

        List<Hospedagem> reservas = hospedagemService.recuperarReservasDeUmCliente("11111111111");
        List<Hospedagem> emAndamento = hospedagemService.recuperarHospedagensEmAndamentoDeUmCliente("11111111111");

        assertEquals(1, reservas.size());
        assertEquals(2, reservas.get(0).getId());
        assertEquals(1, emAndamento.size());
        assertEquals(3, emAndamento.get(0).getId());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            hospedagemService.recuperarReservasDeUmCliente("99999999999"));
    }

    // Previsto até o dia 25, mas saiu no dia 23: o quarto fica livre a partir do dia 23.
    @Test
    void saidaRealLiberaOQuartoAntesDaSaidaPrevista() {
        Hospedagem hospedagem = reservar(maria, quarto101, "20/11/2026 14:00:00", "25/11/2026 12:00:00");
        hospedagem.setDataHoraEntradaReal(strToLocalDateTime("20/11/2026 14:30:00"));
        hospedagem.setDataHoraSaidaReal(strToLocalDateTime("23/11/2026 10:00:00"));

        assertThrows(AcomodacaoIndisponivelException.class, () ->
            reservar(maria, quarto101, "22/11/2026 14:00:00", "24/11/2026 12:00:00"));
        reservar(maria, quarto101, "23/11/2026 14:00:00", "26/11/2026 12:00:00");
    }
}
