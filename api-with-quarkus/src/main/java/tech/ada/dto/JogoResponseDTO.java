package tech.ada.dto;

import io.smallrye.common.constraint.NotNull;
import tech.ada.model.Jogo;

public class JogoResponseDTO {
    public Long id;
    public String titulo;
    public String genero;
    public Double preco;

    public static @NotNull JogoResponseDTO fromEntity(Jogo jogo){
        JogoResponseDTO dto = new JogoResponseDTO();
        dto.id = jogo.getId();
        dto.titulo = jogo.getTitulo();
        dto.genero = jogo.getGenero();
        dto.preco = jogo.getPreco();
        return dto;
    }
}
