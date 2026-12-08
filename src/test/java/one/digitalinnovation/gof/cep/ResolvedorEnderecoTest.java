package one.digitalinnovation.gof.cep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.EnderecoRepository;

class ResolvedorEnderecoTest {

	@Test
	void deveReaproveitarEnderecoDoBancoSemChamarProvedorExterno() {
		EnderecoRepository repository = mock(EnderecoRepository.class);
		ProvedorCep provedorCep = mock(ProvedorCep.class);
		Endereco existente = new Endereco();
		existente.setCep("01001000");
		when(repository.findById("01001000")).thenReturn(Optional.of(existente));

		ResolvedorEndereco resolvedor = new ResolvedorEndereco(repository, provedorCep);
		Endereco resultado = resolvedor.resolverPorCep("01001000");

		assertEquals("01001000", resultado.getCep());
		verifyNoInteractions(provedorCep);
	}

	@Test
	void deveConsultarProvedorESalvarQuandoEnderecoNaoEstiverNoBanco() {
		EnderecoRepository repository = mock(EnderecoRepository.class);
		ProvedorCep provedorCep = mock(ProvedorCep.class);
		Endereco consultado = new Endereco();
		consultado.setCep("01001000");
		when(repository.findById("01001000")).thenReturn(Optional.empty());
		when(provedorCep.consultar("01001000")).thenReturn(consultado);
		when(repository.save(consultado)).thenReturn(consultado);

		ResolvedorEndereco resolvedor = new ResolvedorEndereco(repository, provedorCep);
		Endereco resultado = resolvedor.resolverPorCep("01001000");

		assertEquals("01001000", resultado.getCep());
		verify(provedorCep).consultar("01001000");
		verify(repository).save(consultado);
	}

	@Test
	void clienteServiceImplNaoDeveTerImportsDeHttpCacheOuEnderecoRepository() throws Exception {
		String source = Files.readString(Path.of(
				"src/main/java/one/digitalinnovation/gof/service/impl/ClienteServiceImpl.java"));

		assertFalse(source.contains("RestClient"));
		assertFalse(source.contains("Feign"));
		assertFalse(source.contains("caffeine"));
		assertFalse(source.contains("EnderecoRepository"));
	}
}
