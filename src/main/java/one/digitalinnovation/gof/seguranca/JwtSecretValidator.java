package one.digitalinnovation.gof.seguranca;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Garante na subida da aplicação que a chave JWT possui ao menos 256 bits
 * e impede que perfis publicados (fora de {@code local}/{@code test}) utilizem a chave de desenvolvimento.
 */
@Component
public class JwtSecretValidator {

	public static final String DEV_DEFAULT_KEY = "dev-local-jwt-key-do-not-use-in-production-32b";

	private final Environment environment;
	private final SecurityProperties properties;

	public JwtSecretValidator(Environment environment, SecurityProperties properties) {
		this.environment = environment;
		this.properties = properties;
	}

	@PostConstruct
	public void validarNaSubida() {
		validar(environment.getActiveProfiles(), properties.jwt().secret());
	}

	public void validar(String[] activeProfiles, String secret) {
		boolean devOuTeste = Arrays.stream(activeProfiles)
				.anyMatch(p -> "local".equalsIgnoreCase(p) || "test".equalsIgnoreCase(p));

		if (!devOuTeste && (secret == null || secret.isBlank() || DEV_DEFAULT_KEY.equals(secret))) {
			throw new IllegalStateException(
					"A variável JWT_SECRET é obrigatória e não pode usar a chave de desenvolvimento fora dos perfis local/test.");
		}
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalStateException(
					"A chave de assinatura JWT deve possuir pelo menos 32 bytes (256 bits) para HS256.");
		}
	}
}
