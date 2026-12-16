package com.bndesigner.exceptions.custom;

import org.springframework.http.HttpStatus;

import com.bndesigner.domain.enums.pagamento.StatusPagamento;
import com.bndesigner.exceptions.handler.BusinessException;

public class TransicaoStatusPagamentoInvalidaException extends BusinessException {

	private static final long serialVersionUID = 1L;

	public TransicaoStatusPagamentoInvalidaException(
			Long pagamentoId,
			StatusPagamento statusAtual) {
		super(
				HttpStatus.UNPROCESSABLE_ENTITY,
				"Regra de negócio violada",
				"O pagamento com id %d está com status %s e só pode ser alterado enquanto estiver PENDENTE."
						.formatted(pagamentoId, statusAtual));
	}
}
