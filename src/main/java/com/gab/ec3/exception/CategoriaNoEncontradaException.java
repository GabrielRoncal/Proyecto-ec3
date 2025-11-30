package com.gab.ec3.exception;

public class CategoriaNoEncontradaException extends RuntimeException {
	
	public CategoriaNoEncontradaException(String mensaje) {
		super(mensaje);
	}
}