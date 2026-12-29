package br.com.fuctura.biblioteca.services;

import br.com.fuctura.biblioteca.dtos.LivroRequestDTO;
import br.com.fuctura.biblioteca.enums.Edicao;
import br.com.fuctura.biblioteca.models.Categoria;
import br.com.fuctura.biblioteca.models.Livro;
import br.com.fuctura.biblioteca.repositories.LivroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private LivroService livroService;

    @Test
    void deveSalvarLivroVinculadoACategoria() {
        Categoria categoria = new Categoria(1, "Romance", "Livros de ficção e romance");
        when(categoriaService.buscarPorId(1)).thenReturn(categoria);
        when(livroRepository.save(any(Livro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Livro result = livroService.salvar(new LivroRequestDTO(
                "  Dom Casmurro  ", " Machado de Assis ", null,
                "Clássico da literatura brasileira", Edicao.PRIMEIRA, 1));

        assertEquals("Dom Casmurro", result.getTitulo());
        assertEquals("Machado de Assis", result.getAutor());
        assertEquals(categoria, result.getCategoria());
    }
}
