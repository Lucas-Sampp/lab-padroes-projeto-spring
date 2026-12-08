package one.digitalinnovation.gof.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.dto.EnderecoResponse;
import one.digitalinnovation.gof.dto.PagedResponse;
import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.exception.ProvedorCepException;
import one.digitalinnovation.gof.exception.ResourceNotFoundException;
import one.digitalinnovation.gof.seguranca.SecurityConfig;
import one.digitalinnovation.gof.seguranca.SecurityProperties;
import one.digitalinnovation.gof.service.ClienteService;

@WebMvcTest(ClienteRestController.class)
@Import(SecurityConfig.class)
@EnableConfigurationProperties(SecurityProperties.class)
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
class ClienteRestControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ClienteService clienteService;

	@Test
	void deveRetornarClienteResponseSemExporCamposDaEntidadeEndereco() throws Exception {
		EnderecoResponse endereco = new EnderecoResponse(
				"01001000", "Praça da Sé", "lado ímpar", "Sé", "São Paulo", "SP");
		when(clienteService.buscarPorId(1L))
				.thenReturn(new ClienteResponse(1L, "Lucas", endereco));

		mockMvc.perform(get("/clientes/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nome").value("Lucas"))
				.andExpect(jsonPath("$.endereco.cep").value("01001000"))
				.andExpect(jsonPath("$.endereco.logradouro").value("Praça da Sé"))
				.andExpect(jsonPath("$.endereco.ibge").doesNotExist())
				.andExpect(jsonPath("$.endereco.gia").doesNotExist())
				.andExpect(jsonPath("$.endereco.ddd").doesNotExist())
				.andExpect(jsonPath("$.endereco.siafi").doesNotExist());
	}

	@Test
	void deveListarClientesPaginadosComPadraoDeTamanhoEOrdenacao() throws Exception {
		EnderecoResponse endereco = new EnderecoResponse(
				"01001000", "Praça da Sé", "", "Sé", "São Paulo", "SP");
		PagedResponse<ClienteResponse> page = new PagedResponse<>(
				List.of(new ClienteResponse(1L, "Ana", endereco)),
				0,
				10,
				1L,
				1);
		when(clienteService.buscarTodos(PageRequest.of(0, 10, Sort.by("nome").ascending())))
				.thenReturn(page);

		mockMvc.perform(get("/clientes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].nome").value("Ana"))
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.totalPages").value(1));
	}

	@Test
	void deveRetornar400ProblemJsonQuandoPaginacaoForInvalida() throws Exception {
		mockMvc.perform(get("/clientes").param("page", "-1"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.title").value("Parâmetro de paginação inválido"));

		mockMvc.perform(get("/clientes").param("size", "0"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

		verifyNoInteractions(clienteService);
	}

	@Test
	void deveCriarClienteCom201ELocationNormalizandoCep() throws Exception {
		EnderecoResponse endereco = new EnderecoResponse(
				"01001000", "Praça da Sé", "", "Sé", "São Paulo", "SP");
		when(clienteService.inserir(any(ClienteRequest.class)))
				.thenReturn(new ClienteResponse(10L, "Maria", endereco));

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"  Maria  \",\"cep\":\"01001-000\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/clientes/10"))
				.andExpect(jsonPath("$.id").value(10))
				.andExpect(jsonPath("$.nome").value("Maria"))
				.andExpect(jsonPath("$.endereco.cep").value("01001000"));

		verify(clienteService).inserir(new ClienteRequest("Maria", "01001000"));
	}

	@Test
	void deveRetornar400ProblemJsonComListaDeErrosQuandoEntradaForInvalida() throws Exception {
		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"\",\"cep\":\"01001-00a\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors").isArray())
				.andExpect(jsonPath("$.errors.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));

		verifyNoInteractions(clienteService);
	}

	@Test
	void deveRetornar404ProblemJsonQuandoClienteOuCepNaoExistir() throws Exception {
		when(clienteService.buscarPorId(99L))
				.thenThrow(new ResourceNotFoundException("Cliente não encontrado: 99"));

		mockMvc.perform(get("/clientes/99"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.detail").value("Cliente não encontrado: 99"));

		when(clienteService.inserir(any(ClienteRequest.class)))
				.thenThrow(new CepNaoEncontradoException("99999999"));

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Maria\",\"cep\":\"99999999\"}"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void deveRetornar502ProblemJsonQuandoProvedorCepFalhar() throws Exception {
		when(clienteService.inserir(any(ClienteRequest.class)))
				.thenThrow(new ProvedorCepException("Não foi possível consultar o provedor de CEP.", new RuntimeException("timeout")));

		mockMvc.perform(post("/clientes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"nome\":\"Maria\",\"cep\":\"01001000\"}"))
				.andExpect(status().isBadGateway())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(502))
				.andExpect(jsonPath("$.title").value("Falha no provedor de CEP"));
	}

	@Test
	void deveRetornar500ProblemJsonSemVazarDetalhesInternos() throws Exception {
		when(clienteService.buscarPorId(1L))
				.thenThrow(new IllegalStateException("SELECT * FROM segredo_interno"));

		mockMvc.perform(get("/clientes/1"))
				.andExpect(status().isInternalServerError())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(500))
				.andExpect(jsonPath("$.detail").value("Ocorreu um erro inesperado. Tente novamente mais tarde."));
	}

	@Test
	void deveDeletarCom204SemCorpo() throws Exception {
		mockMvc.perform(delete("/clientes/1"))
				.andExpect(status().isNoContent());

		verify(clienteService).deletar(1L);
	}
}
