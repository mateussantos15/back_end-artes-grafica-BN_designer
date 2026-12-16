package com.bndesigner.controller.pagamento;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bndesigner.dto.request.pagamento.PagamentoCreateRequest;
import com.bndesigner.dto.response.pagamento.PagamentoResponse;
import com.bndesigner.service.pagamento.PagamentoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @PreAuthorize("@autorizacao.donoDoPedidoOuAdmin(#createRequest.pedidoId())")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResponse criar(
            @Valid @RequestBody PagamentoCreateRequest createRequest) {

        return pagamentoService.criar(createRequest);
    }

    @PreAuthorize("@autorizacao.donoDoPagamentoOuAdmin(#id)")
    @GetMapping("/{id}")
    public PagamentoResponse buscarPorId(
            @PathVariable Long id) {

        return pagamentoService.buscarPorId(id);
    }

    @PreAuthorize("@autorizacao.donoDoPedidoOuAdmin(#pedidoId)")
    @GetMapping("/pedido/{pedidoId}")
    public PagamentoResponse buscarPorPedidoId(
            @PathVariable Long pedidoId) {

        return pagamentoService.buscarPorPedidoId(pedidoId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/aprovar")
    public PagamentoResponse aprovar(
            @PathVariable Long id) {
        return pagamentoService.aprovar(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/recusar")
    public PagamentoResponse recusar(
            @PathVariable Long id) {
        return pagamentoService.recusar(id);
    }
}
