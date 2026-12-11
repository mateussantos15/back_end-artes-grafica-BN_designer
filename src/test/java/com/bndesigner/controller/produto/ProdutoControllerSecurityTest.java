package com.bndesigner.controller.produto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bndesigner.config.JwtAuthenticationConverterConfig;
import com.bndesigner.config.MethodSecurityConfig;
import com.bndesigner.config.PasswordConfig;
import com.bndesigner.config.SecurityConfig;
import com.bndesigner.service.produto.ProdutoService;
import com.bndesigner.service.security.UsuarioDetailsService;

@WebMvcTest(ProdutoController.class)
@Import({ SecurityConfig.class, PasswordConfig.class,
		JwtAuthenticationConverterConfig.class, MethodSecurityConfig.class })
@DisplayName("ProdutoController - permissões")
class ProdutoControllerSecurityTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ProdutoService produtoService;
	@MockitoBean
	private UsuarioDetailsService usuarioDetailsService;
	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	@DisplayName("visitante pode consultar um produto")
	void visitantePodeConsultar() throws Exception {
		mockMvc.perform(get("/api/produtos/1"))
				.andExpect(status().isOk());
	}

	@Test
	@DisplayName("visitante não pode remover produto")
	void visitanteNaoPodeRemover() throws Exception {
		mockMvc.perform(delete("/api/produtos/1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	@DisplayName("cliente não pode remover produto")
	void clienteNaoPodeRemover() throws Exception {
		mockMvc.perform(delete("/api/produtos/1"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	@DisplayName("administrador pode remover produto")
	void adminPodeRemover() throws Exception {
		mockMvc.perform(delete("/api/produtos/1"))
				.andExpect(status().isNoContent());
	}
}
