package br.com.biblioteca.exception;

public class RecursoEmUsoException extends RuntimeException {

    public RecursoEmUsoException(String mensagem) {
        super(mensagem);
    }
}
