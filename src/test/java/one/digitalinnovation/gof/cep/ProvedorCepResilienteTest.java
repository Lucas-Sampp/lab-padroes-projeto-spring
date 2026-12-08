package one.digitalinnovation.gof.cep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import com.sun.net.httpserver.HttpServer;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import one.digitalinnovation.gof.cep.provedores.BrasilApiProvedor;
import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.exception.ProvedorCepException;
import one.digitalinnovation.gof.model.Endereco;

class ProvedorCepResilienteTest {

	@Test
	void deveLancarProvedorCepExceptionQuandoExcederReadTimeout() throws Exception {
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/", exchange -> {
			try {
				Thread.sleep(300);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
			byte[] body = "{}".getBytes();
			exchange.sendResponseHeaders(200, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		server.start();
		try {
			SimpleClientHttpRequestFactory rf = new SimpleClientHttpRequestFactory();
			rf.setConnectTimeout(Duration.ofMillis(500));
			rf.setReadTimeout(Duration.ofMillis(80));
			RestClient client = RestClient.builder()
					.baseUrl("http://127.0.0.1:" + server.getAddress().getPort())
					.requestFactory(rf)
					.build();

			BrasilApiProvedor provedor = new BrasilApiProvedor(client);
			assertThrows(ProvedorCepException.class, () -> provedor.consultar("01001000"));
		} finally {
			server.stop(0);
		}
	}

	@Test
	void deveFazerRetryEmFalhaENaoRepetirQuandoNaoEncontrar() {
		AtomicInteger tentativas = new AtomicInteger();
		ProvedorCep instavel = new ProvedorCep() {
			@Override
			public String nome() {
				return "instavel";
			}

			@Override
			public Endereco consultar(String cep) {
				if (tentativas.incrementAndGet() == 1) {
					throw new ProvedorCepException("erro transitório", new RuntimeException("io"));
				}
				Endereco e = new Endereco();
				e.setCep(cep);
				return e;
			}
		};

		Retry retry = Retry.of("test-retry", RetryConfig.custom()
				.maxAttempts(2)
				.waitDuration(Duration.ofMillis(10))
				.ignoreExceptions(CepNaoEncontradoException.class, CallNotPermittedException.class)
				.build());
		CircuitBreaker cb = CircuitBreaker.of("test-cb-ok", CircuitBreakerConfig.custom()
				.ignoreExceptions(CepNaoEncontradoException.class)
				.build());

		ProvedorCepResiliente resiliente = new ProvedorCepResiliente(instavel, retry, cb);
		assertEquals("01001000", resiliente.consultar("01001000").getCep());
		assertEquals(2, tentativas.get());

		AtomicInteger tentativas404 = new AtomicInteger();
		ProvedorCep naoEncontrado = new ProvedorCep() {
			@Override
			public String nome() {
				return "404";
			}

			@Override
			public Endereco consultar(String cep) {
				tentativas404.incrementAndGet();
				throw new CepNaoEncontradoException(cep);
			}
		};
		ProvedorCepResiliente resiliente404 = new ProvedorCepResiliente(naoEncontrado, retry, cb);
		assertThrows(CepNaoEncontradoException.class, () -> resiliente404.consultar("99999999"));
		assertEquals(1, tentativas404.get());
	}

	@Test
	void deveAbrirCircuitoAposFalhasECairParaProximoNaCadeia() {
		AtomicInteger chamadasPrimeiro = new AtomicInteger();
		ProvedorCep falhando = new ProvedorCep() {
			@Override
			public String nome() {
				return "primario";
			}

			@Override
			public Endereco consultar(String cep) {
				chamadasPrimeiro.incrementAndGet();
				throw new ProvedorCepException("fora do ar", new RuntimeException("503"));
			}
		};
		ProvedorCep reserva = new ProvedorCep() {
			@Override
			public String nome() {
				return "reserva";
			}

			@Override
			public Endereco consultar(String cep) {
				Endereco e = new Endereco();
				e.setCep(cep);
				e.setLogradouro("Rua Reserva");
				return e;
			}
		};

		Retry semRetry = Retry.of("no-retry", RetryConfig.custom()
				.maxAttempts(1)
				.ignoreExceptions(CepNaoEncontradoException.class, CallNotPermittedException.class)
				.build());
		CircuitBreaker cb = CircuitBreaker.of("cb-abre", CircuitBreakerConfig.custom()
				.slidingWindowSize(2)
				.minimumNumberOfCalls(2)
				.failureRateThreshold(50f)
				.waitDurationInOpenState(Duration.ofSeconds(30))
				.ignoreExceptions(CepNaoEncontradoException.class)
				.build());

		ProvedorCepResiliente primeiroResiliente = new ProvedorCepResiliente(falhando, semRetry, cb);
		CadeiaProvedoresCep cadeia = new CadeiaProvedoresCep(List.of(primeiroResiliente, reserva));

		assertEquals("Rua Reserva", cadeia.consultar("01001000").getLogradouro());
		assertEquals("Rua Reserva", cadeia.consultar("01001000").getLogradouro());
		assertEquals(CircuitBreaker.State.OPEN, primeiroResiliente.estadoCircuito());
		assertEquals(2, chamadasPrimeiro.get());

		// Com o circuito aberto, a 3ª chamada pula o provedor primário sem invocá-lo
		assertEquals("Rua Reserva", cadeia.consultar("01001000").getLogradouro());
		assertEquals(2, chamadasPrimeiro.get());
	}
}
