package one.digitalinnovation.gof.exception;

/**
 * Exceção lançada quando o provedor externo de CEP falha ou excede o tempo de resposta.
 */
public class ProvedorCepException extends RuntimeException {

	public ProvedorCepException(String message, Throwable cause) {
		super(message, cause);
	}
}
