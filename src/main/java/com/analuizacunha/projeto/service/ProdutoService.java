package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.dao.ProdutoDao;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.ProdutoComConsumosException;
import com.analuizacunha.projeto.model.Produto;
import com.analuizacunha.projeto.util.FabricaDeDaos;

import java.util.List;

public class ProdutoService {
    private final ProdutoDao produtoDao = FabricaDeDaos.getDao(ProdutoDao.class);

    public Produto cadastrar(Produto produto) {
        return produtoDao.cadastrar(produto);
    }

    // Verificar se o produto existe.
    // Só permitir a remoção do produto caso ele não tenha consumos.
    public Produto remover(Integer id) {
        Produto produto = recuperar(id);
        if (produto.getConsumos().isEmpty()) {
            return produtoDao.remover(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                    "Produto com id = " + id + " não encontrado."));
        } else {
            throw new ProdutoComConsumosException(
                "O produto com id = " + id +
                    " não pode ser removido pois possui consumos.");
        }
    }

    public Produto recuperar(Integer id) {
        return produtoDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Produto com id = " + id + " não encontrado."));
    }

    public List<Produto> recuperarTodos() {
        return produtoDao.recuperarTodos();
    }

    public List<Produto> recuperarProdutosOrdenadosPorNome() {
        return produtoDao.recuperarProdutosOrdenadosPorNome();
    }

    public boolean vazio() {
        return produtoDao.vazio();
    }
}
