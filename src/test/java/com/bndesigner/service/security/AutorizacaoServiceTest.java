package com.bndesigner.service.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import com.bndesigner.domain.entity.pedido.Pedido;
import com.bndesigner.domain.entity.usuario.Usuario;
import com.bndesigner.repository.avaliacao.AvaliacaoRepository;
import com.bndesigner.repository.pagamento.PagamentoRepository;
import com.bndesigner.repository.pedido.PedidoRepository;
import com.bndesigner.repository.usuario.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("AutorizacaoService")
class AutorizacaoServiceTest {

	@Mock
	private UsuarioRepository usuarioRepository;
	@Mock
	private AvaliacaoRepository avaliacaoRepository;
	@Mock
	private PedidoRepository pedidoRepository;
	@Mock
	private PagamentoRepository pagamentoRepository;

	@InjectMocks
	private AutorizacaoService autorizacaoService;

	@AfterEach
	void limparContexto() {
		SecurityContextHolder.clearContext();
	}

	private void autenticar(String email, String role) {
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(
						email, null, AuthorityUtils.createAuthorityList(role)));
	}

	private Pedido pedidoDe(String email) {
		return Pedido.builder()
				.usuario(Usuario.builder().email(email).build())
				.build();
	}

	@Nested
	@DisplayName("donoDoPedidoOuAdmin")
	class DonoDoPedido {

		@Test
		@DisplayName("deve permitir o dono do pedido")
		void devePermitirDono() {
			autenticar("ana@email.com", "ROLE_CLIENTE");
			when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoDe("ana@email.com")));

			assertThat(autorizacaoService.donoDoPedidoOuAdmin(1L)).isTrue();
		}

		@Test
		@DisplayName("deve negar outro cliente")
		void deveNegarOutroCliente() {
			autenticar("bia@email.com", "ROLE_CLIENTE");
			when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoDe("ana@email.com")));

			assertThat(autorizacaoService.donoDoPedidoOuAdmin(1L)).isFalse();
		}

		@Test
		@DisplayName("deve negar pedido sem usuário para cliente")
		void deveNegarPedidoSemUsuario() {
			autenticar("ana@email.com", "ROLE_CLIENTE");
			when(pedidoRepository.findById(1L)).thenReturn(Optional.of(new Pedido()));

			assertThat(autorizacaoService.donoDoPedidoOuAdmin(1L)).isFalse();
		}

		@Test
		@DisplayName("deve permitir administrador sem consultar o banco")
		void devePermitirAdmin() {
			autenticar("admin@email.com", "ROLE_ADMIN");

			assertThat(autorizacaoService.donoDoPedidoOuAdmin(1L)).isTrue();
			verifyNoInteractions(pedidoRepository);
		}
	}
}
