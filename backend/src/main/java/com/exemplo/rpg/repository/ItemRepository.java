package com.exemplo.rpg.repository;

import com.exemplo.rpg.model.Item;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {

    // O @EntityGraph gera um JOIN FETCH com categorias: 1 unica consulta SQL, sem N+1
    // e sem LazyInitializationException na serializacao.

    @EntityGraph(attributePaths = "categoria")
    List<Item> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "categoria")
    List<Item> findByNomeContainingIgnoreCaseOrderByIdAsc(String nome);

    @Override
    @EntityGraph(attributePaths = "categoria")
    Optional<Item> findById(Long id);

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    long countByCategoriaId(Long categoriaId);
}
