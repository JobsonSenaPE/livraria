package br.com.fuctura.biblioteca.dtos;

import br.com.fuctura.biblioteca.models.Categoria;

public record CategoriaResponseDTO(Integer id, String nome, String descricao) {
    public static CategoriaResponseDTO from(Categoria categoria) {
        return new CategoriaResponseDTO(categoria.getId(), categoria.getNome(), categoria.getDescricao());
    }
}
