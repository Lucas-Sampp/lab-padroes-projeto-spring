package one.digitalinnovation.gof.exception;

/**
 * Exceção lançada quando os parâmetros de paginação são inválidos.
 */
public class InvalidPaginationException extends RuntimeException {

	public InvalidPaginationException(String message) {
		super(message);
	}
}
