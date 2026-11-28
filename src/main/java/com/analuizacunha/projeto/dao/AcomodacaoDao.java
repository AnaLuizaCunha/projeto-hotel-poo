package com.analuizacunha.projeto.dao;

import com.analuizacunha.projeto.model.Acomodacao;

import java.util.Optional;

public interface AcomodacaoDao extends DaoGenerico<Acomodacao> {
    Optional<Acomodacao> recuperarPorNumeroDoQuarto(int numeroDoQuarto);
}
