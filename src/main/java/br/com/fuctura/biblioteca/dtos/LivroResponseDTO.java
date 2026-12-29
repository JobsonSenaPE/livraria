package br.com.fuctura.biblioteca.dtos;

import br.com.fuctura.biblioteca.enums.Edicao;
import br.com.fuctura.biblioteca.models.Livro;

public record LivroResponseDTO(
        Integer id,
        String titulo,
        String autor,
        String texto,
        String descricao,
        Edicao edicao,
        Integer categoriaId,
        String categoriaNome) {

    public static LivroResponseDTO from(Livro livro) {
        return new LivroResponseDTO(
                livro.getId(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getTexto(),
                livro.getDescricao(),
                livro.getEdicao(),
                livro.getCategoria().getId(),
                livro.getCategoria().getNome());
    }
}
