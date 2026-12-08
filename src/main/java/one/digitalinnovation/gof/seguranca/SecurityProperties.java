package one.digitalinnovation.gof.seguranca;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriedades de segurança JWT e usuários de demonstração (apenas perfil {@code local}).
 */
@ConfigurationProperties(prefix = "seguranca")
public record SecurityProperties(
		JwtConfig jwt,
		DemoConfig demo) {

	public SecurityProperties {
		jwt = jwt == null ? new JwtConfig("", Duration.ofHours(1)) : jwt;
		demo = demo == null ? new DemoConfig(false, "admin", "", "user", "") : demo;
	}

	public record JwtConfig(String secret, Duration expiration) {
		public JwtConfig {
			expiration = expiration == null ? Duration.ofHours(1) : expiration;
		}
	}

	public record DemoConfig(
			boolean enabled,
			String adminUsername,
			String adminPassword,
			String userUsername,
			String userPassword) {
	}
}
