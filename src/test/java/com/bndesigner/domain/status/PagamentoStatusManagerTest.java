package com.bndesigner.domain.status;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.bndesigner.domain.entity.pagamento.Pagamento;
import com.bndesigner.domain.entity.pedido.Pedido;
import com.bndesigner.domain.enums.pagamento.StatusPagamento;
import com.bndesigner.domain.enums.pedido.StatusPedido;

@DisplayName("PagamentoStatusManager")
class PagamentoStatusManagerTest {

	private final PagamentoStatusManager statusManager = new PagamentoStatusManager();

	private Pedido pedido;
	private Pagamento pagamento;

	@BeforeEach
	void setUp() {
		pedido = Pedido.builder()
				.idPedido(1L)
				.statusPedido(StatusPedido.PENDENTE)
				.build();

		pagamento = Pagamento.builder()
				.idPagamento(1L)
				.pedido(pedido)
				.status(StatusPagamento.PENDENTE)
				.build();
	}

	@Nested
	@DisplayName("aprovar")
	class Aprovar {

		@Test
		@DisplayName("deve aprovar o pagamento, registrar a data e marcar o pedido como pago")
		void deveAprovar() {
			statusManager.aprovar(pagamento);

			assertThat(pagamento.getStatus()).isEqualTo(StatusPagamento.APROVADO);
			assertThat(pagamento.getDataPagamento()).isNotNull();
			assertThat(pedido.getStatusPedido()).isEqualTo(StatusPedido.PAGO);
		}
	}

	@Nested
	@DisplayName("recusar")
	class Recusar {

		@Test
		@DisplayName("deve recusar o pagamento e cancelar o pedido")
		void deveRecusar() {
			statusManager.recusar(pagamento);

			assertThat(pagamento.getStatus()).isEqualTo(StatusPagamento.RECUSADO);
			assertThat(pagamento.getDataPagamento()).isNull();
			assertThat(pedido.getStatusPedido()).isEqualTo(StatusPedido.CANCELADO);
		}
	}
}
