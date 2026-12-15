package com.doceraiz.exception;

public class AutenticacaoInvalidaException extends RuntimeException {
    public AutenticacaoInvalidaException() {
        super("E-mail ou senha inválidos.");
    }
}
