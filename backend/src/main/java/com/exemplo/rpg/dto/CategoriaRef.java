package com.exemplo.rpg.dto;

import jakarta.validation.constraints.NotNull;

/** Referencia a uma categoria existente: {"id": 1}. */
public record CategoriaRef(
        @NotNull(message = "O id da categoria é obrigatório")
        Long id) {
}
