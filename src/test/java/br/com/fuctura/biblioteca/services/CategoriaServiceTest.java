package br.com.fuctura.biblioteca.services;

import br.com.fuctura.biblioteca.dtos.CategoriaRequestDTO;
import br.com.fuctura.biblioteca.exceptions.BusinessRuleException;
import br.com.fuctura.biblioteca.exceptions.DuplicateResourceException;
import br.com.fuctura.biblioteca.models.Categoria;
import br.com.fuctura.biblioteca.repositories.CategoriaRepository;
import br.com.fuctura.biblioteca.repositories.LivroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private LivroRepository livroRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void deveSalvarCategoriaNormalizandoEspacos() {
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Categoria result = categoriaService.salvar(
                new CategoriaRequestDTO("  Romance  ", "  Livros de ficção e romance  "));

        assertEquals("Romance", result.getNome());
        assertEquals("Livros de ficção e romance", result.getDescricao());
    }

    @Test
    void deveRejeitarCategoriaDuplicada() {
        when(categoriaRepository.existsByNomeIgnoreCase("Romance")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoriaService.salvar(
                new CategoriaRequestDTO("Romance", "Livros de ficção e romance")));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void deveRejeitarExclusaoDeCategoriaComLivros() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(new Categoria(1, "Romance", "Descrição válida")));
        when(livroRepository.existsByCategoriaId(1)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> categoriaService.deletar(1));
        verify(categoriaRepository, never()).deleteById(any());
    }
}
