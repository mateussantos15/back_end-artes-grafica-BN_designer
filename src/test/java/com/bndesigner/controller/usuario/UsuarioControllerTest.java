package com.bndesigner.controller.usuario;

import com.bndesigner.domain.resolver.UsuarioAutenticadoResolver;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bndesigner.config.JwtAuthenticationConverterConfig;
import com.bndesigner.config.MethodSecurityConfig;
import com.bndesigner.config.PasswordConfig;
import com.bndesigner.config.SecurityConfig;
import com.bndesigner.dto.request.usuario.UsuarioCreateRequest;
import com.bndesigner.dto.request.usuario.UsuarioUpdateRequest;
import com.bndesigner.dto.response.usuario.UsuarioResponse;
import com.bndesigner.service.security.UsuarioDetailsService;
import com.bndesigner.service.usuario.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Import({SecurityConfig.class, 
	PasswordConfig.class, 
	JwtAuthenticationConverterConfig.class, 
	MethodSecurityConfig.class})

@WebMvcTest(UsuarioController.class)
@DisplayName("Testes do UsuarioController")
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;
    @MockitoBean
    private UsuarioAutenticadoResolver usuarioAutenticadoResolver;
    
    @MockitoBean
    private UsuarioDetailsService usuarioDetailsService;

    @Autowired
    private ObjectMapper objectMapper;
    
    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    @DisplayName("Deve criar usuário com sucesso")
    void deveCriarUsuarioComSucesso() throws Exception {
        UsuarioCreateRequest request =
                new UsuarioCreateRequest("Mateus"," ", "mateus@email.com", "123");

        UsuarioResponse response =
                new UsuarioResponse(1L, "Mateus", " ", "mateus@email.com");

        when(usuarioService.criar(any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.idUsuario").value(1L))
            .andExpect(jsonPath("$.email").value("mateus@email.com"));
    }

    @Test
    @DisplayName("Deve buscar usuário por ID com sucesso")
    @WithMockUser(roles = "ADMIN")
    void deveBuscarUsuarioPorIdComSucesso() throws Exception {
        UsuarioResponse response =
                new UsuarioResponse(1L, "Mateus", " ", "mateus@email.com");

        when(usuarioService.buscarPorId(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/usuarios/{id}", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Mateus"));
    }

    @Test
    @DisplayName("Deve listar usuários com sucesso")
    @WithMockUser(roles = "ADMIN")
    void deveListarUsuariosComSucesso() throws Exception {
        UsuarioResponse response =
                new UsuarioResponse(1L, "Mateus", " ", "mateus@email.com");

        Page<UsuarioResponse> page =
                new PageImpl<>(List.of(response));

        when(usuarioService.listar(any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/usuarios"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].email")
                .value("mateus@email.com"));
    }

    @Test
    @DisplayName("Deve atualizar usuário com sucesso")
    @WithMockUser(roles = "ADMIN")
    void deveAtualizarUsuarioComSucesso() throws Exception {
        UsuarioUpdateRequest request =
                new UsuarioUpdateRequest("Mateus Atualizado", "Atualizado", "novo@email.com");

        UsuarioResponse response =
                new UsuarioResponse(1L, "Mateus Atualizado", "Atualizado", "novo@email.com");

        when(usuarioService.atualizar(eq(1L), any()))
                .thenReturn(response);

        mockMvc.perform(put("/api/usuarios/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("novo@email.com"));
    }

    @Test
    @DisplayName("Deve remover usuário com sucesso")
    @WithMockUser(roles = "ADMIN")
    void deveRemoverUsuarioComSucesso() throws Exception {
        mockMvc.perform(delete("/api/usuarios/{id}", 1L))
            .andExpect(status().isNoContent());
    }
    
    @Test
    @WithMockUser(roles = "CLIENTE")
    @DisplayName("Deve negar acesso ao listar usuários para cliente")
    void deveNegarAcessoAoListarUsuariosParaCliente() throws Exception {

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isForbidden());
    }
    
    @Test
    @DisplayName("Deve negar acesso ao listar usuários sem autenticação")
    void deveNegarAcessoAoListarUsuariosSemAutenticacao() throws Exception {

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    @DisplayName("Deve retornar os dados do usuário autenticado")
    void deveBuscarUsuarioAutenticado() throws Exception {
        when(usuarioAutenticadoResolver.buscarId()).thenReturn(1L);
        when(usuarioService.buscarPorId(1L))
                .thenReturn(new UsuarioResponse(1L, "Mateus", "Santos", "mateus@email.com"));

        mockMvc.perform(get("/api/usuarios/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario").value(1L));
    }

    @Test
    @DisplayName("Deve negar /me sem autenticação")
    void deveNegarUsuarioAutenticadoSemLogin() throws Exception {
        mockMvc.perform(get("/api/usuarios/me"))
                .andExpect(status().isUnauthorized());
    }
}
