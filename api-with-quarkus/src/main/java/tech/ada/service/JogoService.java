package tech.ada.service;

import tech.ada.dto.JogoDTO;
import tech.ada.dto.JogoResponseDTO;
import tech.ada.exception.NotFoundException;
import tech.ada.model.Jogo;
import tech.ada.repository.JogoRepository;

import io.quarkus.cache.CacheResult;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.panache.common.Page;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import util.JsonFileUtil;

import java.util.List;

@ApplicationScoped
public class JogoService {

    @Inject
    JogoRepository repository;

    //Cria cache ao listar
    @CacheResult(cacheName = "jogos")
    public Object listar(int page, int size) {
        var jogos = repository.findAll().page(Page.of(page, size));

        return new Object() {
            public final long totalPaginas = jogos.pageCount();
            public final long totalElementos = jogos.count();
            public final int quantidadeItensPorPagina = size;
            public final int pagina = page;
            public final Object jogosLista = jogos.list();
        };
    }


    public List<JogoResponseDTO> listarPorTitulo(String titulo, int page, int size) {
        return repository.findByTitulo(titulo, page, size)
                .stream()
                .map(JogoResponseDTO::fromEntity)
                .toList();
    }


    //Invalida cache ao salvar.
    @Transactional
    @CacheInvalidateAll(cacheName = "jogos")
    public void salvar(JogoDTO dto) {
        Jogo jogo = new Jogo();
        jogo.setTitulo(dto.titulo);
        jogo.setGenero(dto.genero);
        jogo.setPreco(dto.preco);

        repository.persist(jogo);
    }

    //Invalida cache ao atualizar
    @Transactional
    @CacheInvalidateAll(cacheName = "jogos")
    public void atualizar(Long id, JogoDTO dto) {
        Jogo jogo = repository.findById(id);

        if (jogo == null) {
            throw new NotFoundException("Jogo não encontrado");
        }

        jogo.setTitulo(dto.titulo);
        jogo.setGenero(dto.genero);
        jogo.setPreco(dto.preco);
    }

    //Invaldia o cache ao deletar
    @Transactional
    @CacheInvalidateAll(cacheName = "jogos")
    public void deletar(Long id) {
        boolean removido = repository.deleteById(id);

        if (!removido) {
            throw new NotFoundException("Jogo não encontrado");
        }
    }


    @CacheInvalidateAll(cacheName = "jogos")
    @Transactional
    public int importarJogos() {
        List<Jogo> jogos = JsonFileUtil.lerJogosDoJson();

        for (Jogo jogo : jogos) {
            repository.persist(jogo);
        }

        return jogos.size();
    }


    public void atualizarParcial(Long id, JogoDTO dto) {
        Jogo jogo = repository.findById(id);

        if (jogo == null) {
            throw new NotFoundException("Jogo não encontrado");
        }

        if (dto.titulo != null) {
            jogo.setTitulo(dto.titulo);
        }
        if (dto.genero != null) {
            jogo.setGenero(dto.genero);
        }
        if (dto.preco != null) {
            jogo.setPreco(dto.preco);
        }
    }
}