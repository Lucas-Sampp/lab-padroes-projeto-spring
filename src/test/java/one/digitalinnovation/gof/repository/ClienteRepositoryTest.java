package one.digitalinnovation.gof.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;

@DataJpaTest
@ActiveProfiles("test")
class ClienteRepositoryTest {

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private EnderecoRepository enderecoRepository;

	@Test
	void deveGravarEBuscarClienteEEnderecoPorCep() {
		Endereco endereco = new Endereco();
		endereco.setCep("01001000");
		endereco.setLogradouro("Praça da Sé");
		endereco.setBairro("Sé");
		endereco.setLocalidade("São Paulo");
		endereco.setUf("SP");
		enderecoRepository.saveAndFlush(endereco);

		Cliente cliente = new Cliente();
		cliente.setNome("Lucas");
		cliente.setEndereco(endereco);
		Cliente salvo = clienteRepository.saveAndFlush(cliente);

		assertNotNull(salvo.getId());
		Endereco encontrado = enderecoRepository.findById("01001000").orElseThrow();
		assertEquals("Praça da Sé", encontrado.getLogradouro());

		Cliente clienteEncontrado = clienteRepository.findById(salvo.getId()).orElseThrow();
		assertEquals("01001000", clienteEncontrado.getEndereco().getCep());
	}

	@Test
	void deveRejeitarClienteSemEndereco() {
		Cliente semEndereco = new Cliente();
		semEndereco.setNome("Lucas");

		assertThrows(DataIntegrityViolationException.class, () -> clienteRepository.saveAndFlush(semEndereco));
	}

	@Test
	void deveRejeitarClienteSemNome() {
		Endereco endereco = new Endereco();
		endereco.setCep("01001000");
		enderecoRepository.saveAndFlush(endereco);

		Cliente semNome = new Cliente();
		semNome.setEndereco(endereco);

		assertThrows(DataIntegrityViolationException.class, () -> clienteRepository.saveAndFlush(semNome));
	}
}
