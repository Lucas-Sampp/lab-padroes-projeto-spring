package one.digitalinnovation.gof.cep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;

import one.digitalinnovation.gof.observabilidade.CepMetricas;

class ProvedorCepFactoryTest {

	@Test
	void deveMontarProvedoresNaOrdemConfiguradaEEnvolverComCache() {
		CepProperties properties = new CepProperties(
				List.of("awesomeapi", "viacep", "brasilapi"),
				new CepProperties.TimeoutConfig(1000, 1500),
				new CepProperties.RetryConfig(2, 50),
				new CepProperties.CircuitBreakerConfig(50f, 4, 4, 5000, 1),
				new CepProperties.CacheConfig(true, Duration.ofMinutes(5), 100),
				null);

		ProvedorCepFactory factory = new ProvedorCepFactory(properties, CepMetricas.noop());
		List<String> ordem = factory.criarProvedoresOrdenados().stream()
				.map(ProvedorCep::nome)
				.toList();

		assertEquals(List.of("awesomeapi", "viacep", "brasilapi"), ordem);
		assertInstanceOf(ProvedorCepComCache.class, factory.criar());
	}

	@Test
	void deveRejeitarProvedorDesconhecidoNaConfiguracao() {
		CepProperties properties = new CepProperties(
				List.of("provedor-inexistente"),
				null, null, null,
				new CepProperties.CacheConfig(false, Duration.ofMinutes(1), 10),
				null);

		ProvedorCepFactory factory = new ProvedorCepFactory(properties, CepMetricas.noop());
		assertThrows(IllegalArgumentException.class, factory::criar);
	}
}
