package one.digitalinnovation.gof.cep;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriedades de configuração da cadeia de provedores de CEP, resiliência e cache.
 */
@ConfigurationProperties(prefix = "cep")
public record CepProperties(
		List<String> provedores,
		TimeoutConfig timeout,
		RetryConfig retry,
		CircuitBreakerConfig circuitBreaker,
		CacheConfig cache,
		UrlsConfig urls) {

	public CepProperties {
		provedores = provedores == null || provedores.isEmpty()
				? List.of("viacep", "brasilapi", "awesomeapi")
				: List.copyOf(provedores);
		timeout = timeout == null ? new TimeoutConfig(2000, 3000) : timeout;
		retry = retry == null ? new RetryConfig(2, 100) : retry;
		circuitBreaker = circuitBreaker == null ? new CircuitBreakerConfig(50f, 4, 4, 10000, 1) : circuitBreaker;
		cache = cache == null ? new CacheConfig(true, Duration.ofMinutes(10), 500) : cache;
		urls = urls == null
				? new UrlsConfig(
						"https://viacep.com.br/ws",
						"https://brasilapi.com.br/api/cep/v1",
						"https://cep.awesomeapi.com.br/json")
				: urls;
	}

	public record TimeoutConfig(int connectMs, int readMs) {
	}

	public record RetryConfig(int maxAttempts, long waitMs) {
	}

	public record CircuitBreakerConfig(
			float failureRateThreshold,
			int slidingWindowSize,
			int minimumNumberOfCalls,
			long waitDurationOpenMs,
			int permittedHalfOpenCalls) {
	}

	public record CacheConfig(boolean enabled, Duration ttl, long maxSize) {
	}

	public record UrlsConfig(String viacep, String brasilapi, String awesomeapi) {
	}
}
