package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.dao.AcomodacaoDao;
import com.analuizacunha.projeto.exception.AcomodacaoComHospedagensException;
import com.analuizacunha.projeto.exception.DataInvalidaException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.QuartoJaCadastradoException;
import com.analuizacunha.projeto.model.Acomodacao;
import com.analuizacunha.projeto.util.FabricaDeDaos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AcomodacaoService {
    private final AcomodacaoDao acomodacaoDao = FabricaDeDaos.getDao(AcomodacaoDao.class);

    // Não permitir o cadastro de dois quartos com o mesmo número.
    public Acomodacao cadastrar(Acomodacao acomodacao) {
        if (acomodacaoDao.recuperarPorNumeroDoQuarto(acomodacao.getNumeroDoQuarto()).isPresent()) {
            throw new QuartoJaCadastradoException(
                "Já existe uma acomodação cadastrada com o quarto " +
                    acomodacao.getNumeroDoQuarto() + ".");
        }
        return acomodacaoDao.cadastrar(acomodacao);
    }

    // O novo número não pode ser o número de outra acomodação.
    public Acomodacao alterarNumeroDoQuarto(Acomodacao acomodacao, int novoNumero) {
        if (novoNumero != acomodacao.getNumeroDoQuarto() &&
                acomodacaoDao.recuperarPorNumeroDoQuarto(novoNumero).isPresent()) {
            throw new QuartoJaCadastradoException(
                "Já existe uma acomodação cadastrada com o quarto " + novoNumero + ".");
        }
        acomodacao.setNumeroDoQuarto(novoNumero);
        return acomodacao;
    }

    // Verificar se a acomodação existe.
    // Só permitir a remoção da acomodação caso ela não tenha hospedagens.
    public Acomodacao remover(Integer id) {
        Acomodacao acomodacao = recuperar(id);
        if (acomodacao.getHospedagens().isEmpty()) {
            return acomodacaoDao.remover(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                    "Acomodação com id = " + id + " não encontrada."));
        } else {
            throw new AcomodacaoComHospedagensException(
                "A acomodação com id = " + id +
                    " não pode ser removida pois possui hospedagens.");
        }
    }

    public Acomodacao recuperar(Integer id) {
        return acomodacaoDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Acomodação com id = " + id + " não encontrada."));
    }

    // Lançar a exceção EntidadeNaoEncontradaException caso o quarto
    // não seja encontrado.
    public Acomodacao recuperarPorNumeroDoQuarto(int numeroDoQuarto) {
        return acomodacaoDao.recuperarPorNumeroDoQuarto(numeroDoQuarto)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Acomodação com quarto = " + numeroDoQuarto + " não encontrada."));
    }

    // A data e hora de saída deve ser posterior à de entrada.
    // Retornar somente as acomodações que estão livres no período.
    public List<Acomodacao> recuperarAcomodacoesDisponiveis(LocalDateTime entrada, LocalDateTime saida) {
        if (!saida.isAfter(entrada)) {
            throw new DataInvalidaException(
                "A data de saída prevista deve ser posterior à data de entrada prevista.");
        }
        List<Acomodacao> disponiveis = new ArrayList<>();
        for (Acomodacao acomodacao : acomodacaoDao.recuperarTodos()) {
            if (acomodacao.estaDisponivel(entrada, saida))
                disponiveis.add(acomodacao);
        }
        return disponiveis;
    }

    public List<Acomodacao> recuperarTodos() {
        return acomodacaoDao.recuperarTodos();
    }

    public boolean vazio() {
        return acomodacaoDao.vazio();
    }
}
