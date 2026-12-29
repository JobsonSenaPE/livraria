package br.com.fuctura.biblioteca.controllers;

import br.com.fuctura.biblioteca.dtos.LivroRequestDTO;
import br.com.fuctura.biblioteca.dtos.LivroResponseDTO;
import br.com.fuctura.biblioteca.dtos.PageResponseDTO;
import br.com.fuctura.biblioteca.services.LivroService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/livros")
public class LivroController {

    private final LivroService livroService;

    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }

    @GetMapping
    public PageResponseDTO<LivroResponseDTO> listar(
            @RequestParam(required = false) Integer categoria,
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 20, sort = "titulo", direction = Sort.Direction.ASC) Pageable pageable) {
        return PageResponseDTO.from(livroService.buscar(categoria, termo, pageable), LivroResponseDTO::from);
    }

    @GetMapping("/{id}")
    public LivroResponseDTO buscarPorId(@PathVariable Integer id) {
        return LivroResponseDTO.from(livroService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<LivroResponseDTO> salvar(@RequestBody @Valid LivroRequestDTO dto) {
        var livro = livroService.salvar(dto);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(livro.getId()).toUri();
        return ResponseEntity.created(uri).body(LivroResponseDTO.from(livro));
    }

    @PutMapping("/{id}")
    public LivroResponseDTO atualizar(@PathVariable Integer id,
                                       @RequestBody @Valid LivroRequestDTO dto) {
        return LivroResponseDTO.from(livroService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        livroService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
