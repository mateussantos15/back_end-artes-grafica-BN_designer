package com.bndesigner.controller.usuario;

import com.bndesigner.domain.resolver.UsuarioAutenticadoResolver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bndesigner.dto.request.usuario.UsuarioCreateRequest;
import com.bndesigner.dto.request.usuario.UsuarioUpdateRequest;
import com.bndesigner.dto.response.usuario.UsuarioResponse;
import com.bndesigner.service.usuario.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
	
	private final UsuarioService usuarioService;
	private final UsuarioAutenticadoResolver usuarioAutenticadoResolver;
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UsuarioResponse criar(@RequestBody @Valid UsuarioCreateRequest request) {
	    return usuarioService.criar(request);
	}
	
	@GetMapping("/me")
	public UsuarioResponse buscarAutenticado() {
	    return usuarioService.buscarPorId(usuarioAutenticadoResolver.buscarId());
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public UsuarioResponse buscarPorId(@PathVariable Long id) {
	    return usuarioService.buscarPorId(id);
	}
	
	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public Page<UsuarioResponse> listar(Pageable pageable) {
	    return usuarioService.listar(pageable);
	}
	
	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public UsuarioResponse atualizar(
	        @PathVariable Long id,
	        @RequestBody @Valid UsuarioUpdateRequest request
	) {
	    return usuarioService.atualizar(id, request);
	}
	
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void remover(@PathVariable Long id) {
	    usuarioService.deletar(id);
	}
}
