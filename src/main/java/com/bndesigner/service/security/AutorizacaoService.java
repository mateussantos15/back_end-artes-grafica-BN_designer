package com.bndesigner.service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bndesigner.domain.entity.usuario.Usuario;
import com.bndesigner.repository.avaliacao.AvaliacaoRepository;
import com.bndesigner.repository.pagamento.PagamentoRepository;
import com.bndesigner.repository.pedido.PedidoRepository;
import com.bndesigner.repository.usuario.UsuarioRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras de posse usadas nas expressões de {@code @PreAuthorize}.
 * Administradores acessam qualquer recurso; os demais, apenas os próprios.
 */
@Service("autorizacao")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AutorizacaoService {

	private static final String ROLE_ADMIN = "ROLE_ADMIN";

	private final UsuarioRepository usuarioRepository;
	private final AvaliacaoRepository avaliacaoRepository;
	private final PedidoRepository pedidoRepository;
	private final PagamentoRepository pagamentoRepository;

	public boolean mesmoUsuarioOuAdmin(Long usuarioId) {
		return isAdmin() || usuarioRepository.findById(usuarioId)
				.map(this::isUsuarioAutenticado)
				.orElse(false);
	}

	public boolean donoDaAvaliacaoOuAdmin(Long avaliacaoId) {
		return isAdmin() || avaliacaoRepository.findById(avaliacaoId)
				.map(avaliacao -> isUsuarioAutenticado(avaliacao.getUsuario()))
				.orElse(false);
	}

	public boolean donoDoPedidoOuAdmin(Long pedidoId) {
		return isAdmin() || pedidoRepository.findById(pedidoId)
				.map(pedido -> isUsuarioAutenticado(pedido.getUsuario()))
				.orElse(false);
	}

	public boolean donoDoPagamentoOuAdmin(Long pagamentoId) {
		return isAdmin() || pagamentoRepository.findById(pagamentoId)
				.map(pagamento -> isUsuarioAutenticado(pagamento.getPedido().getUsuario()))
				.orElse(false);
	}

	private boolean isUsuarioAutenticado(Usuario usuario) {
		Authentication autenticacao = autenticacaoAtual();

		return usuario != null
				&& autenticacao != null
				&& usuario.getEmail().equals(autenticacao.getName());
	}

	private boolean isAdmin() {
		Authentication autenticacao = autenticacaoAtual();

		return autenticacao != null && autenticacao.getAuthorities()
				.stream()
				.anyMatch(autoridade -> ROLE_ADMIN.equals(autoridade.getAuthority()));
	}

	private Authentication autenticacaoAtual() {
		return SecurityContextHolder.getContext().getAuthentication();
	}
}
