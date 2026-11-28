package com.analuizacunha.projeto.dao.impl;

import com.analuizacunha.projeto.dao.AcomodacaoDao;
import com.analuizacunha.projeto.model.Acomodacao;

import java.util.Optional;

public class AcomodacaoDaoImpl extends DaoGenericoImpl<Acomodacao> implements AcomodacaoDao {

    @Override
    public Optional<Acomodacao> recuperarPorNumeroDoQuarto(int numeroDoQuarto) {
        for (Acomodacao acomodacao : map.values()) {
            if (acomodacao.getNumeroDoQuarto() == numeroDoQuarto) {
                return Optional.of(acomodacao);
            }
        }
        return Optional.empty();
    }
}
