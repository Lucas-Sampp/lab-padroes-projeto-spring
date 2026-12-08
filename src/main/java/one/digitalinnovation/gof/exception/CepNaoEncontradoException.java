package one.digitalinnovation.gof.exception;

/**
 * Exceção lançada quando o CEP informado não é encontrado no provedor externo.
 */
public class CepNaoEncontradoException extends RuntimeException {

	public CepNaoEncontradoException(String cep) {
		super("CEP não encontrado: " + cep);
	}
}
