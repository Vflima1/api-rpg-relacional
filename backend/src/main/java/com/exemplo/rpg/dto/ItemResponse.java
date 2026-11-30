package com.exemplo.rpg.dto;

import com.exemplo.rpg.model.Item;
import com.exemplo.rpg.model.Raridade;

import java.math.BigDecimal;

/** Item com os dados da Categoria embutidos (resultado do JOIN). */
public record ItemResponse(
        Long id,
        String nome,
        Raridade raridade,
        BigDecimal preco,
        Integer nivelMinimo,
        CategoriaResponse categoria) {

    public static ItemResponse from(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getNome(),
                item.getRaridade(),
                item.getPreco(),
                item.getNivelMinimo(),
                CategoriaResponse.from(item.getCategoria()));
    }
}
