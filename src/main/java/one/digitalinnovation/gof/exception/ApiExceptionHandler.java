package one.digitalinnovation.gof.exception;

import java.net.URI;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Tratador global de exceções da API no padrão RFC 9457 ({@link ProblemDetail}).
 */
@RestControllerAdvice
public class ApiExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	public record FieldValidationError(String field, String message) {
	}

	@ExceptionHandler({ ResourceNotFoundException.class, CepNaoEncontradoException.class })
	public ProblemDetail handleNotFound(RuntimeException ex) {
		return createProblem(
				HttpStatus.NOT_FOUND,
				"urn:problem:recurso-nao-encontrado",
				"Recurso não encontrado",
				ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
		List<FieldValidationError> errors = ex.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(this::toFieldValidationError)
				.toList();

		ProblemDetail problem = createProblem(
				HttpStatus.BAD_REQUEST,
				"urn:problem:validacao-entrada",
				"Dados de entrada inválidos",
				"Um ou mais campos estão inválidos.");
		problem.setProperty("errors", errors);
		return problem;
	}

	@ExceptionHandler(InvalidPaginationException.class)
	public ProblemDetail handleInvalidPagination(InvalidPaginationException ex) {
		return createProblem(
				HttpStatus.BAD_REQUEST,
				"urn:problem:paginacao-invalida",
				"Parâmetro de paginação inválido",
				ex.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex) {
		return createProblem(
				HttpStatus.BAD_REQUEST,
				"urn:problem:corpo-ilegivel",
				"Corpo da requisição inválido",
				"Não foi possível ler o JSON enviado.");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		return createProblem(
				HttpStatus.BAD_REQUEST,
				"urn:problem:parametro-invalido",
				"Parâmetro inválido",
				"O parâmetro '" + ex.getName() + "' recebeu um valor com formato inválido.");
	}

	@ExceptionHandler(ProvedorCepException.class)
	public ProblemDetail handleBadGateway(ProvedorCepException ex) {
		log.warn("Falha ao consultar provedor externo de CEP", ex);
		return createProblem(
				HttpStatus.BAD_GATEWAY,
				"urn:problem:provedor-cep-indisponivel",
				"Falha no provedor de CEP",
				ex.getMessage());
	}

	@ExceptionHandler(AuthenticationException.class)
	public ProblemDetail handleUnauthorized(AuthenticationException ex) {
		return createProblem(
				HttpStatus.UNAUTHORIZED,
				"urn:problem:nao-autenticado",
				"Não autenticado",
				"Credenciais inválidas, ausentes ou token expirado.");
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ProblemDetail handleForbidden(AccessDeniedException ex) {
		return createProblem(
				HttpStatus.FORBIDDEN,
				"urn:problem:acesso-negado",
				"Acesso negado",
				"Você não tem permissão para executar esta operação.");
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpected(Exception ex) {
		log.error("Erro inesperado ao processar requisição", ex);
		return createProblem(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"urn:problem:erro-interno",
				"Erro interno do servidor",
				"Ocorreu um erro inesperado. Tente novamente mais tarde.");
	}

	private FieldValidationError toFieldValidationError(FieldError error) {
		return new FieldValidationError(error.getField(), error.getDefaultMessage());
	}

	private ProblemDetail createProblem(HttpStatus status, String type, String title, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setType(URI.create(type));
		problem.setTitle(title);
		return problem;
	}
}
