package br.unitins.tp1.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.model.Memoria;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MemoriaRepository implements PanacheRepository<Memoria> {
    public List<Memoria> findByFabricante(String fabricante) {
        // return find("SELECT e FROM Memoria e WHERE e.fabricante LIKE ?", fabricante).list();
        return find("upper(fabricante.nome) LIKE upper(?1)", "%" + fabricante + "%").list();
    }

    public List<Memoria> findByModelo(String modelo) {
        // return find("SELECT e FROM Memoria e WHERE e.modelo LIKE ?", modelo).list();
        return find("upper(modelo) LIKE upper(?1)", "%" + modelo + "%").list();
    }

    public List<Memoria> findByGigas(String gigas) {
        // return find("SELECT e FROM Memoria e WHERE e.gigas LIKE ?", gigas).list();
        return find("upper(gigas) LIKE upper(?1)", "%" + gigas + "%").list();
    }

    public List<Memoria> findByVelocidade(String velocidade) {
        // return find("SELECT e FROM Memoria e WHERE e.velocidade LIKE ?", velocidade).list();
        return find("upper(velocidade) LIKE upper(?1)", "%" + velocidade + "%").list();
    }
    
    /** Busca do catálogo do e-commerce com filtros opcionais e paginação. */
    public List<Memoria> buscarCatalogo(FiltroProdutoDTO filtro) {
        StringBuilder query = new StringBuilder("1 = 1");
        Map<String, Object> params = new HashMap<>();

        if (filtro.termo() != null && !filtro.termo().isBlank()) {
            query.append(" and (upper(modelo) like :termo or upper(gigas) like :termo"
                    + " or upper(velocidade) like :termo or upper(fabricante.nome) like :termo)");
            params.put("termo", "%" + filtro.termo().trim().toUpperCase() + "%");
        }
        if (filtro.categoriaId() != null) {
            query.append(" and id in (select m.id from Memoria m join m.categorias c where c.id = :categoriaId)");
            params.put("categoriaId", filtro.categoriaId());
        }
        if (filtro.precoMin() != null) {
            query.append(" and preco >= :precoMin");
            params.put("precoMin", filtro.precoMin());
        }
        if (filtro.precoMax() != null) {
            query.append(" and preco <= :precoMax");
            params.put("precoMax", filtro.precoMax());
        }

        return find(query.toString(), Sort.by("preco").and("id"), params)
                .page(Page.of(filtro.pagina(), filtro.tamanho()))
                .list();
    }

    /** Quantos itens de pedido usam a memória (ela já foi comprada). */
    public long countItensPedido(Long memoriaId) {
        return getEntityManager()
                .createQuery("select count(i) from ItemPedido i where i.memoria.id = :id", Long.class)
                .setParameter("id", memoriaId)
                .getSingleResult();
    }

    /** Tira a memória das listas de desejos de todos os clientes. SQL nativo: a tabela de junção não é entidade. */
    public void removerDasListasDesejos(Long memoriaId) {
        getEntityManager()
                .createNativeQuery("delete from lista_desejo where memoria_id = :id")
                .setParameter("id", memoriaId)
                .executeUpdate();
    }

    public long countByCategoria(Long categoriaId) {
        return getEntityManager()
                .createQuery("select count(m) from Memoria m join m.categorias c where c.id = :id", Long.class)
                .setParameter("id", categoriaId)
                .getSingleResult();
    }
}
