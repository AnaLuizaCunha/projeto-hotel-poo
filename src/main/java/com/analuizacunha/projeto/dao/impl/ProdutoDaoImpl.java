package com.analuizacunha.projeto.dao.impl;

import com.analuizacunha.projeto.dao.ProdutoDao;
import com.analuizacunha.projeto.model.Produto;
import com.analuizacunha.projeto.util.ComparadorDeProdutosPorNome;

import java.util.List;

public class ProdutoDaoImpl extends DaoGenericoImpl<Produto> implements ProdutoDao {

    @Override
    public List<Produto> recuperarProdutosOrdenadosPorNome() {
        return map.values()
                  .stream()
                  .sorted(new ComparadorDeProdutosPorNome())
                  .toList();
    }
}
