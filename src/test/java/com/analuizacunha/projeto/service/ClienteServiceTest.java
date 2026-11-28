package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.ZeradorDeDaos;
import com.analuizacunha.projeto.exception.ClienteComHospedagensException;
import com.analuizacunha.projeto.exception.CpfJaCadastradoException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Hospedagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.analuizacunha.projeto.util.Util.strToLocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ClienteServiceTest {

    private ClienteService clienteService;

    @BeforeEach
    void zerarDaos() {
        ZeradorDeDaos.zerarTodos();
        clienteService = new ClienteService();
    }

    @Test
    void cadastrarGeraIdERecuperaPeloId() {
        Cliente cliente = clienteService.cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));

        assertEquals(1, cliente.getId());
        assertEquals("Maria Silva", clienteService.recuperar(1).getNome());
    }

    @Test
    void cadastrarComCpfRepetidoEhRecusadoSemGastarId() {
        clienteService.cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));

        assertThrows(CpfJaCadastradoException.class, () ->
            clienteService.cadastrar(new Cliente("Outra Maria", "11111111111", "Rua B, 20")));

        Cliente joao = clienteService.cadastrar(new Cliente("João Souza", "22222222222", "Rua C, 30"));
        assertEquals(2, joao.getId());
        assertEquals(2, clienteService.recuperarTodos().size());
    }

    @Test
    void recuperarPorCpfEncontraOUnicoCliente() {
        clienteService.cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));
        clienteService.cadastrar(new Cliente("João Souza", "22222222222", "Rua C, 30"));

        assertEquals("João Souza", clienteService.recuperarPorCpf("22222222222").getNome());
    }

    @Test
    void recuperarPorCpfInexistenteLancaExcecao() {
        clienteService.cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));

        assertThrows(EntidadeNaoEncontradaException.class, () ->
            clienteService.recuperarPorCpf("99999999999"));
    }

    @Test
    void removerClienteSemHospedagens() {
        clienteService.cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));

        clienteService.remover(1);

        assertTrue(clienteService.vazio());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            clienteService.recuperarPorCpf("11111111111"));
    }

    @Test
    void removerClienteComHospedagensEhRecusado() {
        Cliente maria = clienteService.cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));
        Acomodacao quarto101 = new AcomodacaoService().cadastrar(new Acomodacao(101, 200));
        new HospedagemService().cadastrar(new Hospedagem(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"),
            maria, quarto101));

        assertThrows(ClienteComHospedagensException.class, () ->
            clienteService.remover(1));
        assertEquals("Maria Silva", clienteService.recuperar(1).getNome());
    }

    @Test
    void removerIdInexistenteLancaExcecao() {
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            clienteService.remover(99));
    }

    @Test
    void recuperarIdInexistenteLancaExcecao() {
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            clienteService.recuperar(99));
    }
}
