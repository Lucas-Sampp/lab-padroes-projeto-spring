package one.digitalinnovation.gof.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import one.digitalinnovation.gof.cep.ProvedorCep;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.ClienteRepository;
import one.digitalinnovation.gof.repository.EnderecoRepository;
import one.digitalinnovation.gof.usuario.Papel;
import one.digitalinnovation.gof.usuario.Usuario;
import one.digitalinnovation.gof.usuario.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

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

	@Autowired
	private JwtEncoder jwtEncoder;

	@MockitoBean
	private ProvedorCep provedorCep;

	@BeforeEach
	void prepararBanco() {
		clienteRepository.deleteAll();
		enderecoRepository.deleteAll();
		usuarioRepository.deleteAll();

		salvarUsuario("leitor", "senha-leitor-123", Papel.USER);
		salvarUsuario("gestor", "senha-admin-123", Papel.ADMIN);

		Endereco endereco = new Endereco();
		endereco.setCep("01001000");
		endereco.setLogradouro("Praça da Sé");
		endereco.setBairro("Sé");
		endereco.setLocalidade("São Paulo");
		endereco.setUf("SP");
		when(provedorCep.consultar("01001000")).thenReturn(endereco);
	}

	@Test
	void deveExecutarFluxoCompletoDeLoginLeituraEscritaERejeicaoPorPapel() throws Exception {
		Usuario leitor = usuarioRepository.findByNome("leitor").orElseThrow();
		assertNotEquals("senha-leitor-123", leitor.getSenhaHash());
		assertTrue(leitor.getSenhaHash().startsWith("$2"));

		// Sem token -> 401 problem+json
		mockMvc.perform(get("/clientes"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(401));

		// Login USER -> token válido
		String userToken = autenticar("leitor", "senha-leitor-123");

		// Leitura com USER -> 200
		mockMvc.perform(get("/clientes")
						.header("Authorization", "Bearer " + userToken))
				.andExpect(status().isOk());

		// Escrita com USER -> 403 problem+json sem alterar banco
		mockMvc.perform(post("/clientes")
						.header("Authorization", "Bearer " + userToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Maria\",\"cep\":\"01001000\"}"))
				.andExpect(status().isForbidden())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(403));
		assertEquals(0, clienteRepository.count());

		// Login ADMIN -> cria (201) e deleta (204)
		String adminToken = autenticar("gestor", "senha-admin-123");

		MvcResult criado = mockMvc.perform(post("/clientes")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Maria\",\"cep\":\"01001000\"}"))
				.andExpect(status().isCreated())
				.andReturn();
		Number id = JsonPath.read(criado.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(delete("/clientes/" + id)
						.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isNoContent());
	}

	@Test
	void deveResponder401IdenticoParaUsuarioInexistenteESenhaErradaESemVazarNosLogs() throws Exception {
		Logger authLogger = (Logger) LoggerFactory.getLogger(AutenticacaoService.class);
		ListAppender<ILoggingEvent> appender = new ListAppender<>();
		appender.start();
		authLogger.addAppender(appender);

		try {
			MvcResult erroUsuarioInexistente = mockMvc.perform(post("/auth/login")
							.contentType(MediaType.APPLICATION_JSON)
							.content("{\"nome\":\"nao-existe\",\"senha\":\"qualquer-senha\"}"))
					.andExpect(status().isUnauthorized())
					.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
					.andReturn();

			MvcResult erroSenhaIncorreta = mockMvc.perform(post("/auth/login")
							.contentType(MediaType.APPLICATION_JSON)
							.content("{\"nome\":\"leitor\",\"senha\":\"senha-errada-999\"}"))
					.andExpect(status().isUnauthorized())
					.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
					.andReturn();

			assertEquals(
					erroUsuarioInexistente.getResponse().getContentAsString(),
					erroSenhaIncorreta.getResponse().getContentAsString());

			String tokenEmitido = autenticar("leitor", "senha-leitor-123");

			List<String> logs = appender.list.stream()
					.map(ILoggingEvent::getFormattedMessage)
					.toList();
			for (String msg : logs) {
				assertFalse(msg.contains("qualquer-senha"));
				assertFalse(msg.contains("senha-errada-999"));
				assertFalse(msg.contains("senha-leitor-123"));
				assertFalse(msg.contains(tokenEmitido));
			}
		} finally {
			authLogger.detachAppender(appender);
		}
	}

	@Test
	void deveRejeitarTokenExpiradoAssinaturaAdulteradaEChaveErradaCom401() throws Exception {
		Instant passado = Instant.now().minusSeconds(120);
		String tokenExpirado = jwtEncoder.encode(JwtEncoderParameters.from(
				JwsHeader.with(MacAlgorithm.HS256).build(),
				JwtClaimsSet.builder()
						.subject("leitor")
						.issuedAt(passado.minusSeconds(60))
						.expiresAt(passado)
						.claim("roles", List.of("USER"))
						.build())).getTokenValue();

		mockMvc.perform(get("/clientes")
						.header("Authorization", "Bearer " + tokenExpirado))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

		String valido = autenticar("leitor", "senha-leitor-123");
		int idxAssinatura = valido.lastIndexOf('.') + 1;
		char alterado = valido.charAt(idxAssinatura) == 'X' ? 'Y' : 'X';
		String adulterado = valido.substring(0, idxAssinatura) + alterado + valido.substring(idxAssinatura + 1);

		mockMvc.perform(get("/clientes")
						.header("Authorization", "Bearer " + adulterado))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

		JwtEncoder outraChaveEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(
				new SecretKeySpec("another-completely-different-32byte-key!".getBytes(StandardCharsets.UTF_8), "HmacSHA256")));
		String tokenOutraChave = outraChaveEncoder.encode(JwtEncoderParameters.from(
				JwsHeader.with(MacAlgorithm.HS256).build(),
				JwtClaimsSet.builder()
						.subject("leitor")
						.issuedAt(Instant.now())
						.expiresAt(Instant.now().plusSeconds(300))
						.claim("roles", List.of("USER"))
						.build())).getTokenValue();

		mockMvc.perform(get("/clientes")
						.header("Authorization", "Bearer " + tokenOutraChave))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void devePermitirAcessoAbertoADocumentacaoComEsquemaBearer() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
	}

	private String autenticar(String nome, String senha) throws Exception {
		MvcResult result = mockMvc.perform(post("/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"" + nome + "\",\"senha\":\"" + senha + "\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
	}

	private void salvarUsuario(String nome, String senha, Papel papel) {
		Usuario u = new Usuario();
		u.setNome(nome);
		u.setSenhaHash(passwordEncoder.encode(senha));
		u.setPapel(papel);
		usuarioRepository.save(u);
	}
}
