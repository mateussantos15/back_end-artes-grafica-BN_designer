package com.bndesigner.domain.status;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.bndesigner.domain.entity.pagamento.Pagamento;
import com.bndesigner.domain.enums.pagamento.StatusPagamento;
import com.bndesigner.domain.enums.pedido.StatusPedido;

/**
 * Concentra as mudanças de status do pagamento e do pedido relacionado.
 * A aprovação manual do admin e, futuramente, o webhook do gateway
 * usam esta mesma classe.
 */
@Component
public class PagamentoStatusManager {

	public void aprovar(Pagamento pagamento) {
		pagamento.setStatus(StatusPagamento.APROVADO);
		pagamento.setDataPagamento(LocalDateTime.now());
		pagamento.getPedido().setStatusPedido(StatusPedido.PAGO);
	}

	public void recusar(Pagamento pagamento) {
		pagamento.setStatus(StatusPagamento.RECUSADO);
		pagamento.getPedido().setStatusPedido(StatusPedido.CANCELADO);
	}
}
