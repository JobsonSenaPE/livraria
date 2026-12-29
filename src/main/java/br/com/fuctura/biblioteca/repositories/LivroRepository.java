package br.com.fuctura.biblioteca.repositories;

import br.com.fuctura.biblioteca.models.Livro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Integer> {
    @EntityGraph(attributePaths = "categoria")
    Optional<Livro> findWithCategoriaById(Integer id);

    @EntityGraph(attributePaths = "categoria")
    Page<Livro> findByCategoriaId(Integer categoriaId, Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Page<Livro> findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(
            String titulo, String autor, Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Page<Livro> findAllBy(Pageable pageable);

    boolean existsByCategoriaId(Integer categoriaId);
}
