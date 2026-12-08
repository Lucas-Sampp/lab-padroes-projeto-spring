package one.digitalinnovation.gof.observabilidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import one.digitalinnovation.gof.cep.CadeiaProvedoresCep;
import one.digitalinnovation.gof.cep.ProvedorCep;
import one.digitalinnovation.gof.cep.ProvedorCepComCache;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.usuario.Papel;
import one.digitalinnovation.gof.usuario.Usuario;
import one.digitalinnovation.gof.usuario.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ObservabilidadeIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void healthDeveResponderSemAuthEMetricasExigemAdmin() throws Exception {
		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));

		mockMvc.perform(get("/actuator/metrics"))
				.andExpect(status().isUnauthorized());

		salvarSeAusente("obs-user", "senha-obs-123", Papel.USER);
		salvarSeAusente("obs-admin", "senha-obs-123", Papel.ADMIN);

		String userToken = login("obs-user", "senha-obs-123");
		mockMvc.perform(get("/actuator/metrics")
						.header("Authorization", "Bearer " + userToken))
				.andExpect(status().isForbidden());

		String adminToken = login("obs-admin", "senha-obs-123");
		mockMvc.perform(get("/actuator/metrics")
						.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk());
	}

	@Test
	void filtroDevePropagarOuGerarCorrelationIdNoCabecalho() throws Exception {
		mockMvc.perform(get("/actuator/health")
						.header(CorrelacaoFiltro.HEADER_CORRELACAO, "req-123-abc"))
				.andExpect(status().isOk())
				.andExpect(header().string(CorrelacaoFiltro.HEADER_CORRELACAO, "req-123-abc"));

		MvcResult semHeader = mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andReturn();
		String gerado = semHeader.getResponse().getHeader(CorrelacaoFiltro.HEADER_CORRELACAO);
		assertNotNull(gerado);
		assertFalse(gerado.isBlank());
	}

	@Test
	void deveContabilizarMetricasDeProvedorECache() {
		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		CepMetricas metricas = new CepMetricas(registry);

		ProvedorCep provedor = new ProvedorCep() {
			@Override
			public String nome() {
				return "viacep";
			}

			@Override
			public Endereco consultar(String cep) {
				Endereco e = new Endereco();
				e.setCep(cep);
				return e;
			}
		};

		CadeiaProvedoresCep cadeia = new CadeiaProvedoresCep(List.of(provedor), metricas);
		ProvedorCepComCache comCache = new ProvedorCepComCache(
				cadeia, Duration.ofMinutes(5), 10, com.github.benmanes.caffeine.cache.Ticker.systemTicker(), metricas);

		comCache.consultar("01001000");
		comCache.consultar("01001000");

		assertEquals(1.0, registry.counter(CepMetricas.METRICA_CACHE, "resultado", "miss").count());
		assertEquals(1.0, registry.counter(CepMetricas.METRICA_CACHE, "resultado", "hit").count());
		assertEquals(1.0, registry.counter(CepMetricas.METRICA_PROVEDOR, "provedor", "viacep", "resultado", "sucesso").count());
	}

	private void salvarSeAusente(String nome, String senha, Papel papel) {
		if (!usuarioRepository.existsByNome(nome)) {
			Usuario u = new Usuario();
			u.setNome(nome);
			u.setSenhaHash(passwordEncoder.encode(senha));
			u.setPapel(papel);
			usuarioRepository.save(u);
		}
	}

	private String login(String nome, String senha) throws Exception {
		MvcResult result = mockMvc.perform(post("/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"" + nome + "\",\"senha\":\"" + senha + "\"}"))
				.andExpect(status().isOk())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
	}
}
