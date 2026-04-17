package tech.ada.service;

import io.quarkus.cache.CacheResult;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import tech.ada.dto.JogoDTO;
import tech.ada.dto.JogoPageResponseDTO;
import tech.ada.dto.JogoResponseDTO;
import tech.ada.exception.NotFoundException;
import tech.ada.model.Jogo;
import tech.ada.repository.JogoRepository;
import util.JsonFileUtil;

import java.util.List;

@ApplicationScoped
public class JogoService {

    @Inject
    JogoRepository repository;

    @CacheResult(cacheName = "jogos")
    public JogoPageResponseDTO listar(int page, int size) {
        var jogos = repository.findAll().page(Page.of(page, size));

        return new JogoPageResponseDTO(
                jogos.pageCount(),
                jogos.count(),
                size,
                page,
                jogos.list().stream().map(JogoResponseDTO::fromEntity).toList()
        );
    }


    public JogoPageResponseDTO listarPorTitulo(String titulo, int page, int size) {
        var jogos = repository.findByTituloQuery(titulo).page(Page.of(page, size));

        return new JogoPageResponseDTO(
                jogos.pageCount(),
                jogos.count(),
                size,
                page,
                jogos.list().stream().map(JogoResponseDTO::fromEntity).toList()
        );
    }

    public JogoResponseDTO buscarPorId(Long id) {
        Jogo jogo = repository.findById(id);

        if (jogo == null) {
            throw new NotFoundException("Jogo não encontrado");
        }

        return JogoResponseDTO.fromEntity(jogo);
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "jogos")
    public JogoResponseDTO salvar(JogoDTO dto) {
        Jogo jogo = new Jogo();
        jogo.setTitulo(dto.titulo);
        jogo.setGenero(dto.genero);
        jogo.setPreco(dto.preco);

        repository.persistAndFlush(jogo);
        return JogoResponseDTO.fromEntity(jogo);
    }

    @Transactional
    @CacheInvalidateAll(cacheName = "jogos")
    public JogoResponseDTO atualizar(Long id, JogoDTO dto) {
        Jogo jogo = repository.findById(id);

        if (jogo == null) {
            throw new NotFoundException("Jogo não encontrado");
        }

        jogo.setTitulo(dto.titulo);
        jogo.setGenero(dto.genero);
        jogo.setPreco(dto.preco);

        return JogoResponseDTO.fromEntity(jogo);
    }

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
}