package one.digitalinnovation.gof.observabilidade;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

/**
 * Instrumentação Micrometer para chamadas de provedores de CEP e acertos de cache.
 */
@Component
public class CepMetricas {

	public static final String METRICA_PROVEDOR = "cep.provedor.chamadas";
	public static final String METRICA_CACHE = "cep.cache.atendimentos";

	private final MeterRegistry meterRegistry;

	public CepMetricas(MeterRegistry meterRegistry) {
		this.meterRegistry = meterRegistry;
	}

	public static CepMetricas noop() {
		return new CepMetricas(new SimpleMeterRegistry());
	}

	public void registrarChamadaProvedor(String provedor, String resultado) {
		meterRegistry.counter(METRICA_PROVEDOR, "provedor", provedor, "resultado", resultado).increment();
	}

	public void registrarCacheHit() {
		meterRegistry.counter(METRICA_CACHE, "resultado", "hit").increment();
	}

	public void registrarCacheMiss() {
		meterRegistry.counter(METRICA_CACHE, "resultado", "miss").increment();
	}
}
