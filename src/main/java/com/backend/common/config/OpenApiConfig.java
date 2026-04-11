package com.backend.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI backendOpenApi() {
        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("DDT Backend API")
                        .version("v1")
                        .description("DDT 后端接口文档"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));

        Paths paths = openAPI.getPaths();
        if (paths == null) {
            paths = new Paths();
            openAPI.setPaths(paths);
        }

        paths.addPathItem("/auth/login", new PathItem().post(loginOperation()));
        paths.addPathItem("/auth/logout", new PathItem().post(logoutOperation()));
        return openAPI;
    }

    private Operation loginOperation() {
        Schema<?> resultSchema = resultSchema(authorizeVoSchema());
        return new Operation()
                .summary("用户登录")
                .description("由 Spring Security 接管的登录接口。使用 application/x-www-form-urlencoded 提交 username 和 password。")
                .requestBody(new RequestBody()
                        .required(true)
                        .content(new Content().addMediaType("application/x-www-form-urlencoded",
                                new MediaType().schema(new ObjectSchema()
                                        .addProperty("username", new Schema<String>().type("string").description("登录用户名或账号"))
                                        .addProperty("password", new Schema<String>().type("string").description("登录密码"))))))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse()
                                .description("登录成功")
                                .content(jsonContent(resultSchema)))
                        .addApiResponse("401", new ApiResponse()
                                .description("登录失败")
                                .content(jsonContent(resultSchema(simpleMessageSchema())))));
    }

    private Operation logoutOperation() {
        Schema<?> resultSchema = resultSchema(simpleMessageSchema());
        return new Operation()
                .summary("退出登录")
                .description("由 Spring Security 接管的退出接口。请求头需要携带 Authorization: Bearer <token>。")
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse()
                                .description("退出成功")
                                .content(jsonContent(resultSchema)))
                        .addApiResponse("401", new ApiResponse()
                                .description("未登录或 token 无效")
                                .content(jsonContent(resultSchema))));
    }

    private Content jsonContent(Schema<?> schema) {
        return new Content().addMediaType("application/json", new MediaType().schema(schema));
    }

    private Schema<?> resultSchema(Schema<?> dataSchema) {
        return new ObjectSchema()
                .addProperty("code", new Schema<Integer>().type("integer").example(200))
                .addProperty("data", dataSchema)
                .addProperty("message", new Schema<String>().type("string").example("success"));
    }

    private Schema<?> authorizeVoSchema() {
        return new ObjectSchema()
                .addProperty("token", new Schema<String>().type("string"))
                .addProperty("username", new Schema<String>().type("string"))
                .addProperty("accountId", new Schema<Integer>().type("integer"))
                .addProperty("role", new Schema<Integer>().type("integer"))
                .addProperty("avatarUrl", new Schema<String>().type("string"))
                .addProperty("email", new Schema<String>().type("string"))
                .addProperty("expire", new Schema<String>().type("string"));
    }

    private Schema<?> simpleMessageSchema() {
        Schema<String> schema = new Schema<>();
        schema.setType("string");
        schema.setExample("Full authentication is required to access this resource");
        return schema;
    }
}
