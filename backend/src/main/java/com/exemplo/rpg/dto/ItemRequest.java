package com.exemplo.rpg.dto;

import com.exemplo.rpg.model.Raridade;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ItemRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
        String nome,

        @NotNull(message = "A raridade é obrigatória (COMUM, INCOMUM, RARO, EPICO ou LENDARIO)")
        Raridade raridade,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.0", message = "O preço não pode ser negativo")
        @Digits(integer = 10, fraction = 2, message = "O preço deve ter no máximo 10 inteiros e 2 decimais")
        BigDecimal preco,

        @Min(value = 1, message = "O nível mínimo deve ser no mínimo 1")
        @Max(value = 100, message = "O nível mínimo deve ser no máximo 100")
        Integer nivelMinimo,

        @NotNull(message = "A categoria é obrigatória")
        @Valid
        CategoriaRef categoria) {

    // Remove espacos nas pontas ANTES da validacao ("a " nao passa como nome de 2 letras)
    public ItemRequest {
        nome = nome == null ? null : nome.trim();
    }
}
