package com.bndesigner.exceptions.custom;

import org.springframework.http.HttpStatus;

import com.bndesigner.exceptions.handler.BusinessException;

public class UsuarioNaoAutenticadoException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public UsuarioNaoAutenticadoException() {
		super(
				HttpStatus.UNAUTHORIZED,
				"Usuário não autenticado",
				"Não foi possível identificar o usuário autenticado.");
	}
}
