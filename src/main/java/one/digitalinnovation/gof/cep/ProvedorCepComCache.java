package one.digitalinnovation.gof.cep;

import java.time.Duration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Ticker;

import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.observabilidade.CepMetricas;

/**
 * <b>Decorator</b> que envolve um {@link ProvedorCep} com cache em memória (Caffeine)
 * configurado com TTL e tamanho máximo.
 */
public class ProvedorCepComCache implements ProvedorCep {

	private final ProvedorCep delegate;
	private final Cache<String, Endereco> cache;
	private final CepMetricas metricas;

	public ProvedorCepComCache(ProvedorCep delegate, Duration ttl, long maxSize) {
		this(delegate, ttl, maxSize, Ticker.systemTicker(), CepMetricas.noop());
	}

	public ProvedorCepComCache(ProvedorCep delegate, Duration ttl, long maxSize, Ticker ticker) {
		this(delegate, ttl, maxSize, ticker, CepMetricas.noop());
	}

	public ProvedorCepComCache(
			ProvedorCep delegate,
			Duration ttl,
			long maxSize,
			Ticker ticker,
			CepMetricas metricas) {
		this.delegate = delegate;
		this.metricas = metricas == null ? CepMetricas.noop() : metricas;
		this.cache = Caffeine.newBuilder()
				.expireAfterWrite(ttl)
				.maximumSize(maxSize)
				.ticker(ticker)
				.build();
	}

	@Override
	public String nome() {
		return delegate.nome();
	}

	@Override
	public Endereco consultar(String cep) {
		Endereco emCache = cache.getIfPresent(cep);
		if (emCache != null) {
			metricas.registrarCacheHit();
			return emCache;
		}
		metricas.registrarCacheMiss();
		Endereco resolvido = delegate.consultar(cep);
		cache.put(cep, resolvido);
		return resolvido;
	}

	public long tamanhoAtual() {
		cache.cleanUp();
		return cache.estimatedSize();
	}
}
