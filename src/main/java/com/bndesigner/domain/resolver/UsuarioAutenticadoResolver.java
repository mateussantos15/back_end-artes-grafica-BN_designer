package com.bndesigner.domain.resolver;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.bndesigner.domain.entity.usuario.Usuario;
import com.bndesigner.exceptions.custom.UsuarioNaoAutenticadoException;
import com.bndesigner.repository.usuario.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UsuarioAutenticadoResolver {

	private final UsuarioRepository usuarioRepository;

	public Long buscarId() {
		Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();

		if (autenticacao == null) {
			throw new UsuarioNaoAutenticadoException();
		}

		return usuarioRepository.findByEmail(autenticacao.getName())
				.map(Usuario::getIdUsuario)
				.orElseThrow(UsuarioNaoAutenticadoException::new);
	}
}
