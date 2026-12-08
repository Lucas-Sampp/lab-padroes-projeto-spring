package one.digitalinnovation.gof.cep;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.github.benmanes.caffeine.cache.Ticker;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import one.digitalinnovation.gof.cep.provedores.AwesomeApiProvedor;
import one.digitalinnovation.gof.cep.provedores.BrasilApiProvedor;
import one.digitalinnovation.gof.cep.provedores.ViaCepProvedor;
import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.observabilidade.CepMetricas;

/**
 * <b>Factory</b> responsável por ler {@link CepProperties} ({@code application.yml}),
 * instanciar os provedores na ordem configurada, aplicar resiliência (timeout, retry e
 * circuit breaker) e envolver a cadeia com o decorator de cache.
 */
@Component
public class ProvedorCepFactory {

	private final CepProperties properties;
	private final CepMetricas metricas;
	private final Map<String, Function<RestClient, ProvedorCep>> criadores;

	public ProvedorCepFactory(CepProperties properties, CepMetricas metricas) {
		this.properties = properties;
		this.metricas = metricas;
		this.criadores = Map.of(
				"viacep", ViaCepProvedor::new,
				"brasilapi", BrasilApiProvedor::new,
				"awesomeapi", AwesomeApiProvedor::new);
	}

	public ProvedorCep criar() {
		CadeiaProvedoresCep cadeia = new CadeiaProvedoresCep(criarProvedoresOrdenados(), metricas);
		if (!properties.cache().enabled()) {
			return cadeia;
		}
		return new ProvedorCepComCache(
				cadeia,
				properties.cache().ttl(),
				properties.cache().maxSize(),
				Ticker.systemTicker(),
				metricas);
	}

	public List<ProvedorCep> criarProvedoresOrdenados() {
		return properties.provedores().stream()
				.map(this::criarProvedorResiliente)
				.toList();
	}

	private ProvedorCep criarProvedorResiliente(String nome) {
		String chave = nome.toLowerCase();
		Function<RestClient, ProvedorCep> criador = criadores.get(chave);
		if (criador == null) {
			throw new IllegalArgumentException("Provedor de CEP desconhecido na configuração: " + nome);
		}
		RestClient restClient = criarRestClient(urlPara(chave));
		ProvedorCep adapter = criador.apply(restClient);
		return new ProvedorCepResiliente(adapter, criarRetry(chave), criarCircuitBreaker(chave));
	}

	private String urlPara(String chave) {
		return switch (chave) {
			case "viacep" -> properties.urls().viacep();
			case "brasilapi" -> properties.urls().brasilapi();
			case "awesomeapi" -> properties.urls().awesomeapi();
			default -> throw new IllegalArgumentException("URL não configurada para provedor: " + chave);
		};
	}

	private RestClient criarRestClient(String baseUrl) {
		SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		requestFactory.setConnectTimeout(Duration.ofMillis(properties.timeout().connectMs()));
		requestFactory.setReadTimeout(Duration.ofMillis(properties.timeout().readMs()));
		return RestClient.builder()
				.baseUrl(baseUrl)
				.requestFactory(requestFactory)
				.build();
	}

	private Retry criarRetry(String nome) {
		RetryConfig config = RetryConfig.custom()
				.maxAttempts(properties.retry().maxAttempts())
				.waitDuration(Duration.ofMillis(properties.retry().waitMs()))
				.ignoreExceptions(CepNaoEncontradoException.class, CallNotPermittedException.class)
				.build();
		return Retry.of("cep-retry-" + nome, config);
	}

	private CircuitBreaker criarCircuitBreaker(String nome) {
		CepProperties.CircuitBreakerConfig cb = properties.circuitBreaker();
		CircuitBreakerConfig config = CircuitBreakerConfig.custom()
				.failureRateThreshold(cb.failureRateThreshold())
				.slidingWindowSize(cb.slidingWindowSize())
				.minimumNumberOfCalls(cb.minimumNumberOfCalls())
				.waitDurationInOpenState(Duration.ofMillis(cb.waitDurationOpenMs()))
				.permittedNumberOfCallsInHalfOpenState(cb.permittedHalfOpenCalls())
				.ignoreExceptions(CepNaoEncontradoException.class)
				.build();
		return CircuitBreaker.of("cep-cb-" + nome, config);
	}
}
