package br.com.fuctura.biblioteca.services;

import br.com.fuctura.biblioteca.dtos.LivroRequestDTO;
import br.com.fuctura.biblioteca.exceptions.ResourceNotFoundException;
import br.com.fuctura.biblioteca.models.Categoria;
import br.com.fuctura.biblioteca.models.Livro;
import br.com.fuctura.biblioteca.repositories.LivroRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final CategoriaService categoriaService;

    public LivroService(LivroRepository livroRepository, CategoriaService categoriaService) {
        this.livroRepository = livroRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public Livro buscarPorId(Integer id) {
        return livroRepository.findWithCategoriaById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro não encontrado. Id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Livro> buscar(Integer categoriaId, String termo, Pageable pageable) {
        if (categoriaId != null) {
            categoriaService.buscarPorId(categoriaId);
            return livroRepository.findByCategoriaId(categoriaId, pageable);
        }
        if (termo != null && !termo.isBlank()) {
            String busca = termo.trim();
            return livroRepository.findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(busca, busca, pageable);
        }
        return livroRepository.findAllBy(pageable);
    }

    @Transactional
    public Livro salvar(LivroRequestDTO dto) {
        Livro livro = new Livro();
        preencher(livro, dto);
        return livroRepository.save(livro);
    }

    @Transactional
    public Livro atualizar(Integer id, LivroRequestDTO dto) {
        Livro livro = buscarPorId(id);
        preencher(livro, dto);
        return livroRepository.save(livro);
    }

    @Transactional
    public void deletar(Integer id) {
        buscarPorId(id);
        livroRepository.deleteById(id);
    }

    private void preencher(Livro livro, LivroRequestDTO dto) {
        Categoria categoria = categoriaService.buscarPorId(dto.categoriaId());
        livro.setTitulo(dto.titulo().trim());
        livro.setAutor(dto.autor().trim());
        livro.setTexto(trimToNull(dto.texto()));
        livro.setDescricao(trimToNull(dto.descricao()));
        livro.setEdicao(dto.edicao());
        livro.setCategoria(categoria);
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
