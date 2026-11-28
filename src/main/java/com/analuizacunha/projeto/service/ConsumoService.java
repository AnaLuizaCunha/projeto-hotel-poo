package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.dao.ConsumoDao;
import com.analuizacunha.projeto.dao.HospedagemDao;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.exception.QuantidadeInvalidaException;
import com.analuizacunha.projeto.model.Consumo;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.util.FabricaDeDaos;

import java.util.List;

public class ConsumoService {
    private final ConsumoDao consumoDao = FabricaDeDaos.getDao(ConsumoDao.class);
    private final HospedagemDao hospedagemDao = FabricaDeDaos.getDao(HospedagemDao.class);

    // Só é possível consumir em uma hospedagem em andamento.
    // A quantidade deve ser maior do que zero.
    // O consumo deve ser adicionado na lista de consumos da hospedagem
    // e na lista de consumos do produto.
    public Consumo cadastrar(Consumo consumo) {
        if (!consumo.getHospedagem().getSituacao().equals("Em andamento")) {
            throw new HospedagemNaoEstaEmAndamentoException(
                "A hospedagem com id = " + consumo.getHospedagem().getId() +
                    " não está em andamento.");
        }
        if (consumo.getQuantidade() <= 0) {
            throw new QuantidadeInvalidaException(
                "A quantidade deve ser maior do que zero.");
        }
        consumo.getHospedagem().getConsumos().add(consumo);
        consumo.getProduto().getConsumos().add(consumo);
        return consumoDao.cadastrar(consumo);
    }

    // Só é possível remover o consumo de uma hospedagem em andamento.
    // O consumo deve ser removido da lista de consumos da hospedagem
    // e da lista de consumos do produto.
    public Consumo remover(Integer id) {
        Consumo consumo = recuperar(id);
        if (!consumo.getHospedagem().getSituacao().equals("Em andamento")) {
            throw new HospedagemNaoEstaEmAndamentoException(
                "O consumo com id = " + id +
                    " não pode ser removido pois a hospedagem não está em andamento.");
        }
        consumo.getHospedagem().getConsumos().remove(consumo);
        consumo.getProduto().getConsumos().remove(consumo);
        return consumoDao.remover(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Consumo com id = " + id + " não encontrado."));
    }

    public Consumo recuperar(Integer id) {
        return consumoDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Consumo com id = " + id + " não encontrado."));
    }

    // Lançar a exceção EntidadeNaoEncontradaException caso a hospedagem
    // não seja encontrada.
    public List<Consumo> recuperarConsumosDeUmaHospedagem(int idHospedagem) {
        Hospedagem hospedagem = hospedagemDao.recuperar(idHospedagem)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Hospedagem com id = " + idHospedagem + " não encontrada."));
        return hospedagem.getConsumos();
    }

    public List<Consumo> recuperarTodos() {
        return consumoDao.recuperarTodos();
    }

    public boolean vazio() {
        return consumoDao.vazio();
    }
}
