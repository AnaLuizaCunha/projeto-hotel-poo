package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.dao.ClienteDao;
import com.analuizacunha.projeto.exception.ClienteComHospedagensException;
import com.analuizacunha.projeto.exception.CpfJaCadastradoException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.util.FabricaDeDaos;

import java.util.List;

public class ClienteService {
    private final ClienteDao clienteDao = FabricaDeDaos.getDao(ClienteDao.class);

    // Não permitir o cadastro de dois clientes com o mesmo CPF.
    public Cliente cadastrar(Cliente cliente) {
        if (clienteDao.recuperarPorCpf(cliente.getCpf()).isPresent()) {
            throw new CpfJaCadastradoException(
                "Já existe um cliente cadastrado com o CPF " + cliente.getCpf() + ".");
        }
        return clienteDao.cadastrar(cliente);
    }

    // Verificar se o cliente existe.
    // Só permitir a remoção do cliente caso ele não tenha hospedagens.
    public Cliente remover(Integer id) {
        Cliente cliente = recuperar(id);
        if (cliente.getHospedagens().isEmpty()) {
            return clienteDao.remover(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                    "Cliente com id = " + id + " não encontrado."));
        } else {
            throw new ClienteComHospedagensException(
                "O cliente com id = " + id +
                    " não pode ser removido pois possui hospedagens.");
        }
    }

    public Cliente recuperar(Integer id) {
        return clienteDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Cliente com id = " + id + " não encontrado."));
    }

    // O CPF identifica um único cliente. Lançar a exceção
    // EntidadeNaoEncontradaException caso o CPF não seja encontrado.
    public Cliente recuperarPorCpf(String cpf) {
        return clienteDao.recuperarPorCpf(cpf)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Cliente com CPF = " + cpf + " não encontrado."));
    }

    public List<Cliente> recuperarTodos() {
        return clienteDao.recuperarTodos();
    }

    public boolean vazio() {
        return clienteDao.vazio();
    }
}
