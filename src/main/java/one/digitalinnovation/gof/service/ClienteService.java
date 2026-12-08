package one.digitalinnovation.gof.service;

import org.springframework.data.domain.Pageable;

import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.dto.PagedResponse;

/**
 * Interface que define o padrão <b>Strategy</b> no domínio de cliente. Com
 * isso, se necessário, podemos ter múltiplas implementações dessa mesma
 * interface.
 * 
 * @author falvojr
 */
public interface ClienteService {

	PagedResponse<ClienteResponse> buscarTodos(Pageable pageable);

	ClienteResponse buscarPorId(Long id);

	ClienteResponse inserir(ClienteRequest request);

	ClienteResponse atualizar(Long id, ClienteRequest request);

	void deletar(Long id);

}
