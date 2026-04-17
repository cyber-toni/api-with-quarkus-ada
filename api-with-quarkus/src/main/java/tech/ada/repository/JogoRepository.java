package tech.ada.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import tech.ada.model.Jogo;

@ApplicationScoped
public class JogoRepository implements PanacheRepository<Jogo> {

    public PanacheQuery<Jogo> findByTituloQuery(String titulo) {
        return find("LOWER(titulo) LIKE LOWER(?1)", "%" + titulo + "%");
    }

}
