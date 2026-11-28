package com.analuizacunha.projeto.dao;

import com.analuizacunha.projeto.model.Produto;

import java.util.List;

public interface ProdutoDao extends DaoGenerico<Produto> {
    List<Produto> recuperarProdutosOrdenadosPorNome();
}
