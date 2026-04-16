package tech.ada.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import tech.ada.model.Jogo;

import java.util.List;

@ApplicationScoped
public class JogoRepository implements PanacheRepository<Jogo> {


    public List<Jogo> findByTitulo(String titulo, int page, int size) {
        return find("LOWER(titulo) LIKE LOWER(?1)", "%" + titulo + "%")
                .page(Page.of(page, size))
                .list();
    }

}
