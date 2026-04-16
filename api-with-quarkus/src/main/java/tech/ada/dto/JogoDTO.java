package tech.ada.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

//DTO e Validation
public class JogoDTO {

    @NotBlank
    public String titulo;

    @NotBlank
    public String genero;

    @NotNull
    @Positive
    public Double preco;
}
