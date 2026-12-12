package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ProdutoServiceImpl implements ProdutoService {

    static final int TAMANHO_MAXIMO = 50;

    @Inject
    MemoriaRepository repository;

    @Override
    public List<Memoria> buscar(FiltroProdutoDTO filtro) {
        if (filtro.pagina() < 0) {
            throw new BadRequestException("A página não pode ser negativa");
        }
        if (filtro.tamanho() < 1 || filtro.tamanho() > TAMANHO_MAXIMO) {
            throw new BadRequestException("O tamanho da página deve estar entre 1 e " + TAMANHO_MAXIMO);
        }
        if (filtro.precoMin() != null && filtro.precoMax() != null
                && filtro.precoMin().compareTo(filtro.precoMax()) > 0) {
            throw new BadRequestException("O preço mínimo não pode ser maior que o preço máximo");
        }
        return repository.buscarCatalogo(filtro);
    }

    @Override
    public Memoria buscarPorId(Long id) {
        Memoria memoria = repository.findById(id);
        if (memoria == null) {
            throw new NotFoundException("Produto não encontrado");
        }
        return memoria;
    }
}
