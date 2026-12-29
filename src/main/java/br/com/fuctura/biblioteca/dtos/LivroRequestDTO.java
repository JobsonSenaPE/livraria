package br.com.fuctura.biblioteca.dtos;

import br.com.fuctura.biblioteca.enums.Edicao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LivroRequestDTO(
        @NotBlank(message = "O título é obrigatório.")
        @Size(min = 2, max = 120, message = "O título deve ter entre 2 e 120 caracteres.")
        String titulo,

        @NotBlank(message = "O autor é obrigatório.")
        @Size(min = 2, max = 120, message = "O autor deve ter entre 2 e 120 caracteres.")
        String autor,

        @Size(max = 2000, message = "O texto deve ter no máximo 2000 caracteres.")
        String texto,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres.")
        String descricao,

        @NotNull(message = "A edição é obrigatória.")
        Edicao edicao,

        @NotNull(message = "A categoria é obrigatória.")
        @Positive(message = "A categoria deve ser um identificador positivo.")
        Integer categoriaId) {
}
