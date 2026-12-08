package one.digitalinnovation.gof.seguranca;

import java.time.Instant;
import java.util.List;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import one.digitalinnovation.gof.usuario.Usuario;

/**
 * Serviço responsável por emitir tokens JWT HS256 com papéis e validade configurável.
 */
@Service
public class TokenService {

	private final JwtEncoder jwtEncoder;
	private final SecurityProperties properties;

	public TokenService(JwtEncoder jwtEncoder, SecurityProperties properties) {
		this.jwtEncoder = jwtEncoder;
		this.properties = properties;
	}

	public TokenGerado gerarToken(Usuario usuario) {
		Instant agora = Instant.now();
		long expiresIn = properties.jwt().expiration().toSeconds();
		Instant expiraEm = agora.plusSeconds(expiresIn);

		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("lab-padroes-projeto-spring")
				.issuedAt(agora)
				.expiresAt(expiraEm)
				.subject(usuario.getNome())
				.claim("roles", List.of(usuario.getPapel().name()))
				.build();

		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new TokenGerado(token, expiresIn);
	}

	public record TokenGerado(String accessToken, long expiresIn) {
	}
}
