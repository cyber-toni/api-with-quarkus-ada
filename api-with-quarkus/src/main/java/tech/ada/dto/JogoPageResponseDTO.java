package tech.ada.dto;

import java.util.List;

public record JogoPageResponseDTO(
        long totalPaginas,
        long totalElementos,
        int quantidadeItensPorPagina,
        int pagina,
        List<JogoResponseDTO> produtos
) {
}