package one.digitalinnovation.gof.seguranca;

public record TokenResponse(
		String accessToken,
		String tokenType,
		long expiresIn) {
}
