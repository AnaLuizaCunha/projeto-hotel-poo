package com.analuizacunha.projeto.dao;

import com.analuizacunha.projeto.model.Cliente;

import java.util.Optional;

public interface ClienteDao extends DaoGenerico<Cliente> {
    Optional<Cliente> recuperarPorCpf(String cpf);
}
