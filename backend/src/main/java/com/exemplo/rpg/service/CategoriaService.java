package com.exemplo.rpg.service;

import com.exemplo.rpg.dto.CategoriaRequest;
import com.exemplo.rpg.dto.CategoriaResponse;
import com.exemplo.rpg.exception.CategoriaEmUsoException;
import com.exemplo.rpg.exception.NomeDuplicadoException;
import com.exemplo.rpg.exception.RecursoNaoEncontradoException;
import com.exemplo.rpg.model.Categoria;
import com.exemplo.rpg.repository.CategoriaRepository;
import com.exemplo.rpg.repository.ItemRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ItemRepository itemRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ItemRepository itemRepository) {
        this.categoriaRepository = categoriaRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll(Sort.by(Sort.Order.asc("nome").ignoreCase()))
                .stream().map(CategoriaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscarPorId(Long id) {
        return CategoriaResponse.from(obter(id));
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest dados) {
        if (categoriaRepository.existsByNomeIgnoreCase(dados.nome())) {
            throw new NomeDuplicadoException("uma categoria", dados.nome());
        }
        Categoria salva = categoriaRepository.saveAndFlush(new Categoria(dados.nome()));
        return CategoriaResponse.from(salva);
    }

    @Transactional
    public void remover(Long id) {
        Categoria categoria = obter(id);
        long vinculados = itemRepository.countByCategoriaId(id);
        if (vinculados > 0) {
            throw new CategoriaEmUsoException(categoria.getNome(), vinculados);
        }
        categoriaRepository.delete(categoria);
        categoriaRepository.flush();
    }

    private Categoria obter(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", id));
    }
}
