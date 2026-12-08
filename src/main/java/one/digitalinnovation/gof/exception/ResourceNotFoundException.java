package one.digitalinnovation.gof.exception;

/**
 * Exceção lançada quando um recurso solicitado não existe na base de dados.
 */
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}
}
