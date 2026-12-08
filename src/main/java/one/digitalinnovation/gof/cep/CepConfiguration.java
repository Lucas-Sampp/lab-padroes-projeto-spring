package one.digitalinnovation.gof.cep;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração Spring que registra o bean principal {@link ProvedorCep} construído pela fábrica.
 */
@Configuration
public class CepConfiguration {

	@Bean
	public ProvedorCep provedorCep(ProvedorCepFactory factory) {
		return factory.criar();
	}
}
