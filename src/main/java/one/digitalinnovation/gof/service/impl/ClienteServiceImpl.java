package one.digitalinnovation.gof.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import one.digitalinnovation.gof.cep.ResolvedorEndereco;
import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.dto.PagedResponse;
import one.digitalinnovation.gof.exception.ResourceNotFoundException;
import one.digitalinnovation.gof.mapper.ClienteMapper;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.repository.ClienteRepository;
import one.digitalinnovation.gof.service.ClienteService;

/**
 * Implementação da <b>Strategy</b> {@link ClienteService}, gerenciada pelo
 * Spring como <b>Singleton</b> ({@link Service}), usando injeção por
 * construtor e delegando a resolução de endereço à fachada {@link ResolvedorEndereco}.
 * 
 * @author falvojr
 */
@Service
public class ClienteServiceImpl implements ClienteService {

	private final ClienteRepository clienteRepository;
	private final ResolvedorEndereco resolvedorEndereco;
	private final ClienteMapper clienteMapper;

	public ClienteServiceImpl(
			ClienteRepository clienteRepository,
			ResolvedorEndereco resolvedorEndereco,
			ClienteMapper clienteMapper) {
		this.clienteRepository = clienteRepository;
		this.resolvedorEndereco = resolvedorEndereco;
		this.clienteMapper = clienteMapper;
	}

	@Override
	public PagedResponse<ClienteResponse> buscarTodos(Pageable pageable) {
		Page<ClienteResponse> page = clienteRepository.findAll(pageable)
				.map(clienteMapper::toResponse);
		return PagedResponse.from(page);
	}

	@Override
	public ClienteResponse buscarPorId(Long id) {
		Cliente cliente = buscarEntidadePorId(id);
		return clienteMapper.toResponse(cliente);
	}

	@Override
	public ClienteResponse inserir(ClienteRequest request) {
		Cliente cliente = clienteMapper.toEntity(request);
		Cliente salvo = salvarClienteComCep(cliente, request.cep());
		return clienteMapper.toResponse(salvo);
	}

	@Override
	public ClienteResponse atualizar(Long id, ClienteRequest request) {
		Cliente clienteBd = buscarEntidadePorId(id);
		clienteBd.setNome(request.nome());
		Cliente atualizado = salvarClienteComCep(clienteBd, request.cep());
		return clienteMapper.toResponse(atualizado);
	}

	@Override
	public void deletar(Long id) {
		if (!clienteRepository.existsById(id)) {
			throw new ResourceNotFoundException("Cliente não encontrado: " + id);
		}
		clienteRepository.deleteById(id);
	}

	private Cliente buscarEntidadePorId(Long id) {
		return clienteRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado: " + id));
	}

	private Cliente salvarClienteComCep(Cliente cliente, String cep) {
		Endereco endereco = resolvedorEndereco.resolverPorCep(cep);
		cliente.setEndereco(endereco);
		return clienteRepository.save(cliente);
	}

}
