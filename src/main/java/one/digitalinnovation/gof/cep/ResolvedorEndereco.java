package one.digitalinnovation.gof.cep;

import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.EnderecoRepository;

/**
 * <b>Facade</b> de resolução de endereço por CEP.
 * Esconde persistência local em {@link EnderecoRepository}, cache, cadeia de provedores
 * e política de resiliência atrás de uma única operação para o domínio de clientes.
 */
@Component
public class ResolvedorEndereco {

	private final EnderecoRepository enderecoRepository;
	private final ProvedorCep provedorCep;

	public ResolvedorEndereco(EnderecoRepository enderecoRepository, ProvedorCep provedorCep) {
		this.enderecoRepository = enderecoRepository;
		this.provedorCep = provedorCep;
	}

	public Endereco resolverPorCep(String cep) {
		return enderecoRepository.findById(cep)
				.orElseGet(() -> consultarEPersistir(cep));
	}

	private Endereco consultarEPersistir(String cep) {
		Endereco novoEndereco = provedorCep.consultar(cep);
		return enderecoRepository.save(novoEndereco);
	}
}
