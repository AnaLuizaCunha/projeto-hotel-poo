package com.analuizacunha.projeto.dao.impl;

import com.analuizacunha.projeto.dao.ClienteDao;
import com.analuizacunha.projeto.model.Cliente;

import java.util.Optional;

public class ClienteDaoImpl extends DaoGenericoImpl<Cliente> implements ClienteDao {

    @Override
    public Optional<Cliente> recuperarPorCpf(String cpf) {
        for (Cliente cliente : map.values()) {
            if (cpf.equals(cliente.getCpf())) {
                return Optional.of(cliente);
            }
        }
        return Optional.empty();
    }
}
