package com.analuizacunha.projeto;

import com.analuizacunha.projeto.dao.AcomodacaoDao;
import com.analuizacunha.projeto.dao.ClienteDao;
import com.analuizacunha.projeto.dao.ConsumoDao;
import com.analuizacunha.projeto.dao.DaoGenerico;
import com.analuizacunha.projeto.dao.FaturaDao;
import com.analuizacunha.projeto.dao.HospedagemDao;
import com.analuizacunha.projeto.dao.ProdutoDao;
import com.analuizacunha.projeto.util.FabricaDeDaos;

import java.util.LinkedHashMap;

// Os DAOs são únicos (guardados na FabricaDeDaos), então cada teste
// precisa começar com todos eles vazios. Acrescentar aqui cada DAO novo.
public class ZeradorDeDaos {

    public static void zerarTodos() {
        zerar(FabricaDeDaos.getDao(ClienteDao.class));
        zerar(FabricaDeDaos.getDao(AcomodacaoDao.class));
        zerar(FabricaDeDaos.getDao(ProdutoDao.class));
        zerar(FabricaDeDaos.getDao(HospedagemDao.class));
        zerar(FabricaDeDaos.getDao(ConsumoDao.class));
        zerar(FabricaDeDaos.getDao(FaturaDao.class));
    }

    private static <V> void zerar(DaoGenerico<V> dao) {
        dao.setMap(new LinkedHashMap<>());
        dao.setContador(0);
    }
}
