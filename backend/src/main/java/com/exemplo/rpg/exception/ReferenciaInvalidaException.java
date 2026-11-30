package com.exemplo.rpg.exception;

/** Corpo da requisicao referencia um registro que nao existe (HTTP 400, apontando o campo). */
public class ReferenciaInvalidaException extends RuntimeException {

    private final String campo;

    public ReferenciaInvalidaException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
