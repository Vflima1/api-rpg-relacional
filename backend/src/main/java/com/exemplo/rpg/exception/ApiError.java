package com.exemplo.rpg.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        int status,
        String erro,
        String mensagem,
        Map<String, String> campos,
        LocalDateTime timestamp) {

    public static ApiError of(int status, String erro, String mensagem) {
        return new ApiError(status, erro, mensagem, null, LocalDateTime.now());
    }

    public static ApiError of(int status, String erro, String mensagem, Map<String, String> campos) {
        return new ApiError(status, erro, mensagem, campos, LocalDateTime.now());
    }
}
