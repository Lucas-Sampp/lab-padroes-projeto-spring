package one.digitalinnovation.gof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.jayway.jsonpath.JsonPath;
import com.sun.net.httpserver.HttpServer;

import one.digitalinnovation.gof.observabilidade.CepMetricas;
import one.digitalinnovation.gof.repository.ClienteRepository;
import one.digitalinnovation.gof.repository.EnderecoRepository;
import one.digitalinnovation.gof.usuario.Papel;
import one.digitalinnovation.gof.usuario.Usuario;
import one.digitalinnovation.gof.usuario.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class FluxoCompletoPostgresIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

	private static HttpServer mockViaCepServer;

	@DynamicPropertySource
	static void configurarMockCep(DynamicPropertyRegistry registry) throws IOException {
		mockViaCepServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		mockViaCepServer.createContext("/ws/", exchange -> {
			String body = """
					{"cep":"01001-000","logradouro":"Praça da Sé","complemento":"lado ímpar","bairro":"Sé","localidade":"São Paulo","uf":"SP"}
					""";
			byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, bytes.length);
			exchange.getResponseBody().write(bytes);
			exchange.close();
		});
		mockViaCepServer.start();
		registry.add("cep.urls.viacep", () -> "http://127.0.0.1:" + mockViaCepServer.getAddress().getPort() + "/ws");
		registry.add("cep.provedores", () -> "viacep");
	}

	@AfterAll
	static void encerrarMockCep() {
		if (mockViaCepServer != null) {
			mockViaCepServer.stop(0);
		}
	}

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private EnderecoRepository enderecoRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void limpar() {
		clienteRepository.deleteAll();
		enderecoRepository.deleteAll();
		usuarioRepository.deleteAll();
	}

	@Test
	void deveExecutarFluxoCompletoLoginCrudEmPostgresSemRedeExterna() throws Exception {
		Usuario admin = new Usuario();
		admin.setNome("it-admin");
		admin.setSenhaHash(passwordEncoder.encode("senha-it-123"));
		admin.setPapel(Papel.ADMIN);
		usuarioRepository.save(admin);

		// 1. Login real
		MvcResult loginResult = mockMvc.perform(post("/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"it-admin\",\"senha\":\"senha-it-123\"}"))
				.andExpect(status().isOk())
				.andReturn();
		String token = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.accessToken");

		// 2. Criar cliente (consulta HttpServer local -> grava Endereco e Cliente no Postgres)
		MvcResult criado = mockMvc.perform(post("/clientes")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"  Lucas Postgres  \",\"cep\":\"01001-000\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.nome").value("Lucas Postgres"))
				.andExpect(jsonPath("$.endereco.cep").value("01001000"))
				.andReturn();
		Number id = JsonPath.read(criado.getResponse().getContentAsString(), "$.id");

		// 3. Consultar paginado e por ID
		mockMvc.perform(get("/clientes")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1));

		mockMvc.perform(get("/clientes/" + id)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.endereco.logradouro").value("Praça da Sé"));

		// 4. Atualizar
		mockMvc.perform(put("/clientes/" + id)
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Lucas Atualizado\",\"cep\":\"01001000\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Lucas Atualizado"));

		// 5. Métrica de CEP registrada no Actuator para ADMIN
		mockMvc.perform(get("/actuator/metrics/" + CepMetricas.METRICA_PROVEDOR)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.measurements[0].value").value(1.0));

		// 6. Deletar e confirmar 404 após remoção
		mockMvc.perform(delete("/clientes/" + id)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/clientes/" + id)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isNotFound());
		assertEquals(0, clienteRepository.count());
	}
}
