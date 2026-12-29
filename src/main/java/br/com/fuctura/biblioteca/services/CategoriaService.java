package br.com.fuctura.biblioteca.services;

import br.com.fuctura.biblioteca.dtos.CategoriaRequestDTO;
import br.com.fuctura.biblioteca.exceptions.BusinessRuleException;
import br.com.fuctura.biblioteca.exceptions.DuplicateResourceException;
import br.com.fuctura.biblioteca.exceptions.ResourceNotFoundException;
import br.com.fuctura.biblioteca.models.Categoria;
import br.com.fuctura.biblioteca.repositories.CategoriaRepository;
import br.com.fuctura.biblioteca.repositories.LivroRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final LivroRepository livroRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, LivroRepository livroRepository) {
        this.categoriaRepository = categoriaRepository;
        this.livroRepository = livroRepository;
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada. Id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Categoria> buscarPorNome(String nome) {
        return categoriaRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome.trim());
    }

    @Transactional(readOnly = true)
    public List<Categoria> buscarTodos() {
        return categoriaRepository.findAll(Sort.by(Sort.Direction.ASC, "nome"));
    }

    @Transactional
    public Categoria salvar(CategoriaRequestDTO dto) {
        String nome = dto.nome().trim();
        if (categoriaRepository.existsByNomeIgnoreCase(nome)) {
            throw new DuplicateResourceException("Já existe uma categoria com o nome '" + nome + "'.");
        }
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setDescricao(dto.descricao().trim());
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria atualizar(Integer id, CategoriaRequestDTO dto) {
        Categoria categoria = buscarPorId(id);
        String nome = dto.nome().trim();
        if (categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new DuplicateResourceException("Já existe uma categoria com o nome '" + nome + "'.");
        }
        categoria.setNome(nome);
        categoria.setDescricao(dto.descricao().trim());
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void deletar(Integer id) {
        buscarPorId(id);
        if (livroRepository.existsByCategoriaId(id)) {
            throw new BusinessRuleException("Não é possível excluir uma categoria que possui livros.");
        }
        categoriaRepository.deleteById(id);
    }
}
