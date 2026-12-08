package one.digitalinnovation.gof.cep;

import java.util.function.Supplier;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import one.digitalinnovation.gof.exception.ProvedorCepException;
import one.digitalinnovation.gof.model.Endereco;

/**
 * <b>Decorator</b> de resiliência por provedor, aplicando {@link Retry} e {@link CircuitBreaker}.
 */
public class ProvedorCepResiliente implements ProvedorCep {

	private final ProvedorCep delegate;
	private final Retry retry;
	private final CircuitBreaker circuitBreaker;

	public ProvedorCepResiliente(ProvedorCep delegate, Retry retry, CircuitBreaker circuitBreaker) {
		this.delegate = delegate;
		this.retry = retry;
		this.circuitBreaker = circuitBreaker;
	}

	@Override
	public String nome() {
		return delegate.nome();
	}

	@Override
	public Endereco consultar(String cep) {
		Supplier<Endereco> comCircuito = CircuitBreaker.decorateSupplier(circuitBreaker, () -> delegate.consultar(cep));
		Supplier<Endereco> comRetry = Retry.decorateSupplier(retry, comCircuito);
		try {
			return comRetry.get();
		} catch (CallNotPermittedException ex) {
			throw new ProvedorCepException("Circuito aberto para provedor " + delegate.nome() + ".", ex);
		}
	}

	public CircuitBreaker.State estadoCircuito() {
		return circuitBreaker.getState();
	}
}
