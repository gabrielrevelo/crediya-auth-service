package com.crediya.auth.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI apiDocumentation() {
        return new OpenAPI()
                .info(new Info()
                        .title("CrediYa - Authentication Service")
                        .description("HU1: Registro de usuarios en CrediYa")
                        .version("1.0.0"))
                .paths(buildPaths())
                .components(new io.swagger.v3.oas.models.Components()
                        .addSchemas("RegisterUserRequestDTO", buildRegisterUserSchema())
                        .addSchemas("ApiResponse", buildApiResponseSchema())
                        .addResponses("SuccessResponse", buildSuccessResponse())
                        .addResponses("ErrorResponse", buildErrorResponse())
                        .addExamples("RegisterSuccess", buildSuccessExample())
                        .addExamples("EmailExists", buildEmailExistsExample())
                        .addExamples("SalaryLimit", buildSalaryLimitExample())
                        .addExamples("RegisterRequest", buildRequestExample()));
    }

    private Paths buildPaths() {
        return new Paths()
                .addPathItem("/api/v1/usuarios", buildRegisterUserPath());
    }

    private PathItem buildRegisterUserPath() {
        return new PathItem()
                .post(new Operation()
                        .tags(List.of("HU1 - Registro de Usuarios"))
                        .summary("Registrar usuario - HU1")
                        .description("Permite registrar un nuevo usuario en CrediYa con validaciones de negocio")
                        .operationId("registerUser")
                        .requestBody(buildRequestBody())
                        .responses(new io.swagger.v3.oas.models.responses.ApiResponses()
                                .addApiResponse("201", buildSuccessResponse())
                                .addApiResponse("400", buildErrorResponse())));
    }

    private RequestBody buildRequestBody() {
        return new RequestBody()
                .required(true)
                .description("Datos del usuario a registrar")
                .content(new Content()
                        .addMediaType("application/json", new MediaType()
                                .schema(new Schema<>().$ref("#/components/schemas/RegisterUserRequestDTO"))
                                .examples(Map.of("example", new Example().$ref("#/components/examples/RegisterRequest")))));
    }

    private Schema<?> buildRegisterUserSchema() {
        return new Schema<>()
                .type("object")
                .description("Datos para registrar usuario")
                .addProperty("name", new Schema<>().type("string").description("Nombre").example("Gabriel"))
                .addProperty("lastName", new Schema<>().type("string").description("Apellido").example("Revelo"))
                .addProperty("birthDate", new Schema<>().type("string").format("date").description("Fecha nacimiento").example("2000-01-01"))
                .addProperty("address", new Schema<>().type("string").description("Dirección").example("Calle 123"))
                .addProperty("phone", new Schema<>().type("string").description("Teléfono").example("3001234567"))
                .addProperty("email", new Schema<>().type("string").format("email").description("Email").example("user@email.com"))
                .addProperty("baseSalary", new Schema<>().type("number").format("double").description("Salario base").example(1000000))
                .required(List.of("name", "lastName", "email", "baseSalary"));
    }

    private Schema<?> buildApiResponseSchema() {
        return new Schema<>()
                .type("object")
                .description("Respuesta estándar de la API")
                .addProperty("success", new Schema<>().type("boolean").description("Indica si la operación fue exitosa"))
                .addProperty("message", new Schema<>().type("string").description("Mensaje descriptivo"))
                .addProperty("data", new Schema<>().type("object").description("Datos de respuesta"))
                .addProperty("error", new Schema<>().type("string").description("Código de error si aplica"));
    }

    private Example buildRequestExample() {
        return new Example()
                .summary("Ejemplo de registro")
                .description("Datos válidos para registrar un usuario")
                .value(Map.of(
                        "name", "Gabriel",
                        "lastName", "Revelo",
                        "birthDate", "2000-01-01",
                        "address", "Calle 123",
                        "phone", "3001234567",
                        "email", "user@email.com",
                        "baseSalary", 1000000
                ));
    }

    private ApiResponse buildSuccessResponse() {
        return new ApiResponse()
                .description("Usuario registrado exitosamente")
                .content(new Content()
                        .addMediaType("application/json", new MediaType()
                                .schema(new Schema<>().$ref("#/components/schemas/ApiResponse"))
                                .examples(Map.of("success", new Example().$ref("#/components/examples/RegisterSuccess")))));
    }

    private ApiResponse buildErrorResponse() {
        return new ApiResponse()
                .description("Error en el registro")
                .content(new Content()
                        .addMediaType("application/json", new MediaType()
                                .schema(new Schema<>().$ref("#/components/schemas/ApiResponse"))
                                .examples(Map.of(
                                        "emailExists", new Example().$ref("#/components/examples/EmailExists"),
                                        "salaryLimit", new Example().$ref("#/components/examples/SalaryLimit")
                                ))));
    }

    private Example buildSuccessExample() {
        return new Example()
                .summary("Registro exitoso")
                .value(Map.of(
                        "success", true,
                        "message", "User registered successfully",
                        "data", Map.of(
                                "id", 1,
                                "name", "Gabriel",
                                "lastName", "Revelo",
                                "email", "gabriel@email.com",
                                "baseSalary", 1000000.0
                        )
                ));
    }

    private Example buildEmailExistsExample() {
        return new Example()
                .summary("Email ya registrado")
                .value(Map.of(
                        "success", false,
                        "error", "Email is already registered"
                ));
    }

    private Example buildSalaryLimitExample() {
        return new Example()
                .summary("Salario excedido")
                .value(Map.of(
                        "success", false,
                        "error", "Salary exceeds the maximum allowed limit"
                ));
    }
}
