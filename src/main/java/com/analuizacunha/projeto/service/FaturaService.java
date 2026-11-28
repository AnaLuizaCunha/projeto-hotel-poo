package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.dao.ClienteDao;
import com.analuizacunha.projeto.dao.FaturaDao;
import com.analuizacunha.projeto.dao.HospedagemDao;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Fatura;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.util.FabricaDeDaos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FaturaService {
    private final FaturaDao faturaDao = FabricaDeDaos.getDao(FaturaDao.class);
    private final HospedagemDao hospedagemDao = FabricaDeDaos.getDao(HospedagemDao.class);
    private final ClienteDao clienteDao = FabricaDeDaos.getDao(ClienteDao.class);

    // Só é possível fechar a conta de uma hospedagem em andamento.
    // A data e hora da saída real é a data e hora do sistema.
    // O valor da fatura é o valor das diárias previstas mais o valor dos consumos.
    // A fatura deve ser ligada à hospedagem.
    public Fatura fecharConta(int idHospedagem) {
        Hospedagem hospedagem = hospedagemDao.recuperar(idHospedagem)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Hospedagem com id = " + idHospedagem + " não encontrada."));
        if (!hospedagem.getSituacao().equals("Em andamento")) {
            throw new HospedagemNaoEstaEmAndamentoException(
                "A hospedagem com id = " + idHospedagem + " não está em andamento.");
        }
        hospedagem.setDataHoraSaidaReal(LocalDateTime.now());
        Fatura fatura = new Fatura(hospedagem.calcularValorTotal(), hospedagem);
        hospedagem.setFatura(fatura);
        return faturaDao.cadastrar(fatura);
    }

    public Fatura recuperar(Integer id) {
        return faturaDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Fatura com id = " + id + " não encontrada."));
    }

    // Lançar a exceção EntidadeNaoEncontradaException caso o cliente
    // não seja encontrado. Retornar as faturas das hospedagens do cliente.
    public List<Fatura> recuperarFaturasDeUmCliente(String cpf) {
        Cliente cliente = clienteDao.recuperarPorCpf(cpf)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Cliente com CPF = " + cpf + " não encontrado."));
        List<Fatura> faturas = new ArrayList<>();
        for (Hospedagem hospedagem : cliente.getHospedagens()) {
            if (hospedagem.getFatura() != null)
                faturas.add(hospedagem.getFatura());
        }
        return faturas;
    }

    public List<Fatura> recuperarTodos() {
        return faturaDao.recuperarTodos();
    }

    public boolean vazio() {
        return faturaDao.vazio();
    }
}
