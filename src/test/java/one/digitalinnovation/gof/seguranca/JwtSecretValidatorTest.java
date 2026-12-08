package one.digitalinnovation.gof.seguranca;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class JwtSecretValidatorTest {

	@Test
	void deveRecusarChaveDevOuAusenteEmProducao() {
		MockEnvironment env = new MockEnvironment().withProperty("dummy", "1");
		env.setActiveProfiles("prod");
		JwtSecretValidator validator = new JwtSecretValidator(
				env,
				new SecurityProperties(new SecurityProperties.JwtConfig(JwtSecretValidator.DEV_DEFAULT_KEY, Duration.ofHours(1)), null));

		assertThrows(IllegalStateException.class, validator::validarNaSubida);
		assertThrows(IllegalStateException.class, () -> validator.validar(new String[] { "prod" }, ""));
		assertThrows(IllegalStateException.class, () -> validator.validar(new String[] { "prod" }, "curta"));
	}

	@Test
	void deveAceitarChaveForteEmProducaoEChaveDevEmLocal() {
		MockEnvironment env = new MockEnvironment();
		JwtSecretValidator validator = new JwtSecretValidator(
				env,
				new SecurityProperties(new SecurityProperties.JwtConfig(JwtSecretValidator.DEV_DEFAULT_KEY, Duration.ofHours(1)), null));

		assertDoesNotThrow(() -> validator.validar(new String[] { "local" }, JwtSecretValidator.DEV_DEFAULT_KEY));
		assertDoesNotThrow(() -> validator.validar(new String[] { "test" }, JwtSecretValidator.DEV_DEFAULT_KEY));
		assertDoesNotThrow(() -> validator.validar(
				new String[] { "prod" },
				"prod-signing-key-with-at-least-32-bytes-length"));
	}
}
