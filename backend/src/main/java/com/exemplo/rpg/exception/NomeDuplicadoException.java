package com.exemplo.rpg.exception;

public class NomeDuplicadoException extends RuntimeException {

    /** @param recurso ex.: "um item", "uma categoria" */
    public NomeDuplicadoException(String recurso, String nome) {
        super("Já existe " + recurso + " com o nome '" + nome + "'");
    }
}
