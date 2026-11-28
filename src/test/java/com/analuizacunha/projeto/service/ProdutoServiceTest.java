package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.ZeradorDeDaos;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.ProdutoComConsumosException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Consumo;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.model.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.analuizacunha.projeto.util.Util.strToLocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ProdutoServiceTest {

    private ProdutoService produtoService;

    @BeforeEach
    void zerarDaos() {
        ZeradorDeDaos.zerarTodos();
        produtoService = new ProdutoService();
    }

    @Test
    void recuperarProdutosOrdenadosPorNome() {
        produtoService.cadastrar(new Produto("Refrigerante", 8));
        produtoService.cadastrar(new Produto("Água", 5));
        produtoService.cadastrar(new Produto("Chocolate", 10));
        produtoService.cadastrar(new Produto("Cerveja", 12));

        List<Produto> produtos = produtoService.recuperarProdutosOrdenadosPorNome();

        assertEquals("Cerveja", produtos.get(0).getNome());
        assertEquals("Chocolate", produtos.get(1).getNome());
        assertEquals("Refrigerante", produtos.get(2).getNome());
        assertEquals("Água", produtos.get(3).getNome());
        assertEquals("Refrigerante", produtoService.recuperarTodos().get(0).getNome());
    }

    @Test
    void removerProdutoSemConsumos() {
        produtoService.cadastrar(new Produto("Água", 5));

        produtoService.remover(1);

        assertTrue(produtoService.vazio());
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            produtoService.recuperar(1));
    }

    @Test
    void removerProdutoComConsumosEhRecusado() {
        Produto agua = produtoService.cadastrar(new Produto("Água", 5));
        Cliente maria = new ClienteService().cadastrar(new Cliente("Maria Silva", "11111111111", "Rua A, 10"));
        Acomodacao quarto101 = new AcomodacaoService().cadastrar(new Acomodacao(101, 200));
        HospedagemService hospedagemService = new HospedagemService();
        Hospedagem hospedagem = hospedagemService.cadastrar(new Hospedagem(
            strToLocalDateTime("20/11/2026 14:00:00"), strToLocalDateTime("25/11/2026 12:00:00"),
            maria, quarto101));
        hospedagemService.registrarEntrada(1);
        new ConsumoService().cadastrar(new Consumo(1, hospedagem, agua));

        assertThrows(ProdutoComConsumosException.class, () ->
            produtoService.remover(1));
        assertEquals("Água", produtoService.recuperar(1).getNome());
    }

    @Test
    void idInexistenteLancaExcecao() {
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            produtoService.recuperar(99));
        assertThrows(EntidadeNaoEncontradaException.class, () ->
            produtoService.remover(99));
    }
}
