package one.digitalinnovation.gof.cep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

import com.github.benmanes.caffeine.cache.Ticker;

import one.digitalinnovation.gof.model.Endereco;

class ProvedorCepComCacheTest {

	@Test
	void deveAcertarCacheDentroDoTtlEExpirarAposPrazo() {
		AtomicInteger chamadas = new AtomicInteger();
		AtomicLong nanos = new AtomicLong();
		Ticker ticker = nanos::get;

		ProvedorCep delegado = new ProvedorCep() {
			@Override
			public String nome() {
				return "falso";
			}

			@Override
			public Endereco consultar(String cep) {
				chamadas.incrementAndGet();
				Endereco endereco = new Endereco();
				endereco.setCep(cep);
				endereco.setLogradouro("Rua Teste " + chamadas.get());
				return endereco;
			}
		};

		ProvedorCepComCache cache = new ProvedorCepComCache(delegado, Duration.ofSeconds(10), 2, ticker);

		assertEquals("Rua Teste 1", cache.consultar("01001000").getLogradouro());
		assertEquals("Rua Teste 1", cache.consultar("01001000").getLogradouro());
		assertEquals(1, chamadas.get());

		nanos.addAndGet(Duration.ofSeconds(11).toNanos());

		assertEquals("Rua Teste 2", cache.consultar("01001000").getLogradouro());
		assertEquals(2, chamadas.get());
	}

	@Test
	void deveRespeitarTamanhoMaximoDoCache() {
		AtomicLong nanos = new AtomicLong();
		ProvedorCep delegado = new ProvedorCep() {
			@Override
			public String nome() {
				return "falso";
			}

			@Override
			public Endereco consultar(String cep) {
				Endereco endereco = new Endereco();
				endereco.setCep(cep);
				return endereco;
			}
		};

		ProvedorCepComCache cache = new ProvedorCepComCache(delegado, Duration.ofMinutes(5), 2, nanos::get);
		cache.consultar("01001000");
		cache.consultar("01310100");
		cache.consultar("05424020");

		assertTrue(cache.tamanhoAtual() <= 2);
	}
}
