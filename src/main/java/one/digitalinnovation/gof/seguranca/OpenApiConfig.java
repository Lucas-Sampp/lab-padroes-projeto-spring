package one.digitalinnovation.gof.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;

/**
 * Configura o esquema Bearer JWT no OpenAPI para habilitar o botão Authorize no Swagger UI.
 */
@Configuration
@SecurityScheme(
		name = "bearerAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "bearer",
		bearerFormat = "JWT")
public class OpenApiConfig {

	@Bean
	public OpenAPI customOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("API Cadastro de Clientes")
						.version("1.0")
						.description("API REST com padrões de projeto, resolução resiliente de CEP e autenticação JWT."))
				.addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
	}
}
