package com.analuizacunha.projeto.service;

import com.analuizacunha.projeto.dao.ClienteDao;
import com.analuizacunha.projeto.dao.HospedagemDao;
import com.analuizacunha.projeto.exception.AcomodacaoIndisponivelException;
import com.analuizacunha.projeto.exception.DataInvalidaException;
import com.analuizacunha.projeto.exception.EntidadeNaoEncontradaException;
import com.analuizacunha.projeto.exception.HospedagemNaoEstaEmAndamentoException;
import com.analuizacunha.projeto.exception.HospedagemNaoPodeSerCanceladaException;
import com.analuizacunha.projeto.model.Cliente;
import com.analuizacunha.projeto.model.Hospedagem;
import com.analuizacunha.projeto.util.FabricaDeDaos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HospedagemService {
    private final HospedagemDao hospedagemDao = FabricaDeDaos.getDao(HospedagemDao.class);
    private final ClienteDao clienteDao = FabricaDeDaos.getDao(ClienteDao.class);

    // A data e hora de saída prevista deve ser posterior à de entrada prevista.
    // A acomodação deve estar disponível no período.
    // A hospedagem deve ser adicionada na lista de hospedagens do cliente
    // e na lista de hospedagens da acomodação.
    public Hospedagem cadastrar(Hospedagem hospedagem) {
        if (!hospedagem.getDataHoraSaidaPrevista().isAfter(hospedagem.getDataHoraEntradaPrevista())) {
            throw new DataInvalidaException(
                "A data de saída prevista deve ser posterior à data de entrada prevista.");
        }
        if (!hospedagem.getAcomodacao().estaDisponivel(hospedagem.getDataHoraEntradaPrevista(),
                                                        hospedagem.getDataHoraSaidaPrevista())) {
            throw new AcomodacaoIndisponivelException(
                "O quarto " + hospedagem.getAcomodacao().getNumeroDoQuarto() +
                    " já está ocupado nesse período.");
        }
        hospedagem.getCliente().getHospedagens().add(hospedagem);
        hospedagem.getAcomodacao().getHospedagens().add(hospedagem);
        return hospedagemDao.cadastrar(hospedagem);
    }

    // Só é possível registrar a entrada de uma hospedagem reservada.
    // A data e hora da entrada real é a data e hora do sistema.
    public Hospedagem registrarEntrada(Integer id) {
        Hospedagem hospedagem = recuperar(id);
        if (hospedagem.getDataHoraEntradaReal() != null) {
            throw new HospedagemNaoEstaEmAndamentoException(
                "A entrada da hospedagem com id = " + id + " já foi registrada.");
        }
        hospedagem.setDataHoraEntradaReal(LocalDateTime.now());
        return hospedagem;
    }

    // Só é possível cancelar uma reserva cuja entrada ainda não foi registrada.
    // A hospedagem deve ser removida da lista de hospedagens do cliente
    // e da lista de hospedagens da acomodação.
    public Hospedagem cancelar(Integer id) {
        Hospedagem hospedagem = recuperar(id);
        if (hospedagem.getDataHoraEntradaReal() != null) {
            throw new HospedagemNaoPodeSerCanceladaException(
                "A hospedagem com id = " + id +
                    " não pode ser cancelada pois a entrada já foi registrada.");
        }
        hospedagem.getCliente().getHospedagens().remove(hospedagem);
        hospedagem.getAcomodacao().getHospedagens().remove(hospedagem);
        return hospedagemDao.remover(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Hospedagem com id = " + id + " não encontrada."));
    }

    public Hospedagem recuperar(Integer id) {
        return hospedagemDao.recuperar(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Hospedagem com id = " + id + " não encontrada."));
    }

    // Lançar a exceção EntidadeNaoEncontradaException caso o cliente
    // não seja encontrado.
    public List<Hospedagem> recuperarHospedagensDeUmCliente(String cpf) {
        Cliente cliente = clienteDao.recuperarPorCpf(cpf)
            .orElseThrow(() -> new EntidadeNaoEncontradaException(
                "Cliente com CPF = " + cpf + " não encontrado."));
        return cliente.getHospedagens();
    }

    // Retornar somente as hospedagens do cliente que ainda não tiveram a entrada registrada.
    public List<Hospedagem> recuperarReservasDeUmCliente(String cpf) {
        List<Hospedagem> reservas = new ArrayList<>();
        for (Hospedagem hospedagem : recuperarHospedagensDeUmCliente(cpf)) {
            if (hospedagem.getSituacao().equals("Reservada"))
                reservas.add(hospedagem);
        }
        return reservas;
    }

    // Retornar somente as hospedagens do cliente com entrada registrada e sem saída.
    public List<Hospedagem> recuperarHospedagensEmAndamentoDeUmCliente(String cpf) {
        List<Hospedagem> emAndamento = new ArrayList<>();
        for (Hospedagem hospedagem : recuperarHospedagensDeUmCliente(cpf)) {
            if (hospedagem.getSituacao().equals("Em andamento"))
                emAndamento.add(hospedagem);
        }
        return emAndamento;
    }

    public List<Hospedagem> recuperarTodos() {
        return hospedagemDao.recuperarTodos();
    }

    public boolean vazio() {
        return hospedagemDao.vazio();
    }
}
