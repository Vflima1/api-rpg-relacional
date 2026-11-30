package com.exemplo.rpg.exception;

/** Tentativa de excluir uma categoria que ainda possui itens vinculados (HTTP 409). */
public class CategoriaEmUsoException extends RuntimeException {

    public CategoriaEmUsoException(String nome, long quantidadeItens) {
        super("Não é possível excluir a categoria '" + nome + "': existem "
                + quantidadeItens + " item(ns) vinculado(s) a ela");
    }
}
