package com.exemplo.rpg.service;

import com.exemplo.rpg.dto.ItemRequest;
import com.exemplo.rpg.dto.ItemResponse;
import com.exemplo.rpg.exception.NomeDuplicadoException;
import com.exemplo.rpg.exception.RecursoNaoEncontradoException;
import com.exemplo.rpg.exception.ReferenciaInvalidaException;
import com.exemplo.rpg.model.Categoria;
import com.exemplo.rpg.model.Item;
import com.exemplo.rpg.repository.CategoriaRepository;
import com.exemplo.rpg.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoriaRepository categoriaRepository;

    public ItemService(ItemRepository itemRepository, CategoriaRepository categoriaRepository) {
        this.itemRepository = itemRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> listar(String nome) {
        List<Item> itens = (nome == null || nome.isBlank())
                ? itemRepository.findAllByOrderByIdAsc()
                : itemRepository.findByNomeContainingIgnoreCaseOrderByIdAsc(nome.trim());
        return itens.stream().map(ItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse buscarPorId(Long id) {
        return ItemResponse.from(obter(id));
    }

    @Transactional
    public ItemResponse criar(ItemRequest dados) {
        Categoria categoria = obterCategoria(dados.categoria().id());
        if (itemRepository.existsByNomeIgnoreCase(dados.nome())) {
            throw new NomeDuplicadoException("um item", dados.nome());
        }
        Item item = new Item();
        aplicar(item, dados, categoria);
        return ItemResponse.from(itemRepository.saveAndFlush(item));
    }

    @Transactional
    public ItemResponse atualizar(Long id, ItemRequest dados) {
        Item existente = obter(id);
        Categoria categoria = obterCategoria(dados.categoria().id());
        if (itemRepository.existsByNomeIgnoreCaseAndIdNot(dados.nome(), id)) {
            throw new NomeDuplicadoException("um item", dados.nome());
        }
        aplicar(existente, dados, categoria);
        return ItemResponse.from(itemRepository.saveAndFlush(existente));
    }

    @Transactional
    public void remover(Long id) {
        itemRepository.delete(obter(id));
    }

    // ---------- auxiliares ----------

    private Item obter(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item", id));
    }

    /** A FK enviada no corpo precisa existir: senao 400 apontando o campo "categoria" (e nao 500). */
    private Categoria obterCategoria(Long id) {
        return categoriaRepository.findById(id).orElseThrow(() ->
                new ReferenciaInvalidaException("categoria", "Categoria não encontrada com id " + id));
    }

    private void aplicar(Item item, ItemRequest dados, Categoria categoria) {
        item.setNome(dados.nome());
        item.setRaridade(dados.raridade());
        item.setPreco(dados.preco());
        item.setNivelMinimo(dados.nivelMinimo() == null ? 1 : dados.nivelMinimo());
        item.setCategoria(categoria);
    }
}
