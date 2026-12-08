package one.digitalinnovation.gof.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ClienteRequestTest {

	private static Validator validator;

	@BeforeAll
	static void setUpValidator() {
		validator = Validation.buildDefaultValidatorFactory().getValidator();
	}

	@Test
	void deveNormalizarNomeECepComHifen() {
		ClienteRequest request = new ClienteRequest("  Maria Silva  ", " 01001-000 ");

		assertEquals("Maria Silva", request.nome());
		assertEquals("01001000", request.cep());
		assertTrue(validator.validate(request).isEmpty());
	}

	@Test
	void deveRejeitarCepComLetrasMesmoAposNormalizacao() {
		ClienteRequest request = new ClienteRequest("Maria Silva", "01001-00a");

		Set<ConstraintViolation<ClienteRequest>> violations = validator.validate(request);
		assertFalse(violations.isEmpty());
	}

	@Test
	void deveRejeitarNomeCurtoECepCurto() {
		ClienteRequest request = new ClienteRequest("A", "123");

		Set<ConstraintViolation<ClienteRequest>> violations = validator.validate(request);
		assertEquals(2, violations.size());
	}
}
