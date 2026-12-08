package one.digitalinnovation.gof.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import one.digitalinnovation.gof.cep.ProvedorCep;
import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.dto.PagedResponse;
import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.exception.ResourceNotFoundException;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.ClienteRepository;
import one.digitalinnovation.gof.repository.EnderecoRepository;

@SpringBootTest
@ActiveProfiles("test")
class ClienteServiceIntegrationTest {

	@Autowired
	private ClienteService clienteService;

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private EnderecoRepository enderecoRepository;

	@MockitoBean
	private ProvedorCep provedorCep;

	@BeforeEach
	void limparBase() {
		clienteRepository.deleteAll();
		enderecoRepository.deleteAll();
	}

	@Test
	void devePaginarEOrdenarClientesPorNomeNoBanco() {
		Endereco endereco = new Endereco();
		endereco.setCep("01001000");
		endereco.setLogradouro("Praça da Sé");
		endereco.setBairro("Sé");
		endereco.setLocalidade("São Paulo");
		endereco.setUf("SP");
		when(provedorCep.consultar("01001000")).thenReturn(endereco);

		clienteService.inserir(new ClienteRequest("Carlos", "01001-000"));
		clienteService.inserir(new ClienteRequest("Ana", "01001000"));
		clienteService.inserir(new ClienteRequest("Bruno", "01001000"));

		PagedResponse<ClienteResponse> primeiraPagina = clienteService.buscarTodos(
				PageRequest.of(0, 2, Sort.by("nome").ascending()));
		assertEquals(2, primeiraPagina.content().size());
		assertEquals("Ana", primeiraPagina.content().get(0).nome());
		assertEquals("Bruno", primeiraPagina.content().get(1).nome());
		assertEquals(3, primeiraPagina.totalElements());
		assertEquals(2, primeiraPagina.totalPages());

		PagedResponse<ClienteResponse> segundaPagina = clienteService.buscarTodos(
				PageRequest.of(1, 2, Sort.by("nome").ascending()));
		assertEquals(1, segundaPagina.content().size());
		assertEquals("Carlos", segundaPagina.content().get(0).nome());
	}

	@Test
	void devePropagarCepNaoEncontradoSemPersistirCliente() {
		when(provedorCep.consultar("99999999")).thenThrow(new CepNaoEncontradoException("99999999"));

		assertThrows(CepNaoEncontradoException.class,
				() -> clienteService.inserir(new ClienteRequest("Ana", "99999999")));
		assertEquals(0, clienteRepository.count());
	}

	@Test
	void deveLancarResourceNotFoundAoBuscarOuDeletarClienteInexistente() {
		assertThrows(ResourceNotFoundException.class, () -> clienteService.buscarPorId(999L));
		assertThrows(ResourceNotFoundException.class, () -> clienteService.deletar(999L));
	}
}
