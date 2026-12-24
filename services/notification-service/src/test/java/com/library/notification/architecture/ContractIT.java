package com.library.notification.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import com.library.notification.common.security.Role;
import com.library.notification.support.IntegrationTest;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.io.IOException;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import tools.jackson.databind.json.JsonMapper;

/** Checks the running API against its published contract: URLs, permissions and field names. */
@IntegrationTest
class ContractIT {

  private static final Path CONTRACT = Path.of("../../contracts/notification-service/openapi.yaml");
  private static final Map<String, Object> DOCUMENT = load();

  private final MockMvc mockMvc;
  private final JsonMapper jsonMapper;
  private final RequestMappingHandlerMapping mappings;

  ContractIT(
      @Autowired MockMvc mockMvc,
      @Autowired JsonMapper jsonMapper,
      @Autowired @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mappings) {
    this.mockMvc = mockMvc;
    this.jsonMapper = jsonMapper;
    this.mappings = mappings;
  }

  @Test
  void endpoints_comparedWithContract_areTheSame() {
    var published = new TreeSet<String>();
    operations().forEach(operation -> published.add(operation.method() + " " + operation.path()));

    var implemented = new TreeSet<String>();
    mappings
        .getHandlerMethods()
        .forEach((info, handler) ->
            info.getPatternValues().stream()
                .filter(path -> path.startsWith("/api/"))
                .forEach(path ->
                    info.getMethodsCondition()
                        .getMethods()
                        .forEach(method -> implemented.add(method + " " + path))));

    assertThat(implemented).isEqualTo(published);
  }

  @Test
  void dtoFields_comparedWithContract_areTheSame() {
    Map<String, Object> schemas = child(child(DOCUMENT, "components"), "schemas");
    List<Class<?>> dtos =
        new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("com.library.notification.feature")
                .stream()
                .filter(type -> type.getPackageName().endsWith(".dto"))
                .<Class<?>>map(JavaClass::reflect)
                .filter(type -> schemas.containsKey(type.getSimpleName()))
                .toList();

    assertThat(dtos).isNotEmpty();
    for (Class<?> dto : dtos) {
      assertThat(Arrays.stream(dto.getRecordComponents()).map(RecordComponent::getName))
          .as(dto.getSimpleName())
          .containsExactlyInAnyOrderElementsOf(
              child(child(schemas, dto.getSimpleName()), "properties").keySet());
    }
  }

  @ParameterizedTest
  @MethodSource("operations")
  void call_byEachRole_followsPublishedPermissions(Operation operation) throws Exception {
    assertThat(status(operation, null)).as("no token").isEqualTo(401);
    for (Role role : Role.values()) {
      if ("-".equals(operation.permissions().get(role.name()))) {
        assertThat(status(operation, role)).as(role.name()).isEqualTo(403);
      } else {
        assertThat(status(operation, role)).as(role.name()).isNotIn(400, 401, 403, 500);
      }
    }
  }

  private int status(Operation operation, Role role) throws Exception {
    MockHttpServletRequestBuilder call =
        request(HttpMethod.valueOf(operation.method()), operation.path(), pathVariables(operation));
    operation.queryParameters().forEach(call::queryParam);
    operation.headers().forEach(call::header);
    if (operation.body() != null) {
      call.contentType(MediaType.APPLICATION_JSON)
          .content(jsonMapper.writeValueAsString(operation.body()));
    }
    if (role != null) {
      call.with(
          jwt()
              .jwt(token -> token.subject(UUID.randomUUID().toString()))
              .authorities(new SimpleGrantedAuthority("ROLE_" + role)));
    }
    return mockMvc.perform(call).andReturn().getResponse().getStatus();
  }

  private static Object[] pathVariables(Operation operation) {
    return operation.path().contains("{") ? new Object[] {UUID.randomUUID()} : new Object[0];
  }

  static Stream<Operation> operations() {
    var operations = new ArrayList<Operation>();
    child(DOCUMENT, "paths")
        .forEach((path, methods) ->
            asMap(methods)
                .forEach((method, operation) ->
                    operations.add(Operation.of(path, method.toUpperCase(), asMap(operation)))));
    return operations.stream();
  }

  private static Map<String, Object> load() {
    try (var reader = Files.newBufferedReader(CONTRACT)) {
      return new Yaml(new SafeConstructor(new LoaderOptions())).load(reader);
    } catch (IOException ex) {
      throw new IllegalStateException("Contract not found: " + CONTRACT.toAbsolutePath(), ex);
    }
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> asMap(Object node) {
    return (Map<String, Object>) node;
  }

  private static Map<String, Object> child(Map<String, Object> node, String name) {
    return asMap(node.get(name));
  }

  /** Builds the smallest value the schema accepts, so that the call gets past validation. */
  private static Object sample(Map<String, Object> schema) {
    if (schema.get("$ref") instanceof String ref) {
      return sample(
          child(
              child(child(DOCUMENT, "components"), "schemas"),
              ref.substring(ref.lastIndexOf('/') + 1)));
    }
    return switch ((String) schema.get("type")) {
      case "object" -> {
        var value = new LinkedHashMap<String, Object>();
        for (Object field : (List<?>) schema.get("required")) {
          value.put((String) field, sample(child(child(schema, "properties"), (String) field)));
        }
        yield value;
      }
      case "array" -> List.of(sample(child(schema, "items")));
      case "integer" -> 0;
      case "number" -> 1000;
      case "boolean" -> true;
      default ->
          switch (String.valueOf(schema.get("format"))) {
            case "uuid" -> UUID.randomUUID().toString();
            case "date" -> "2035-01-01";
            case "email" -> "contract@example.com";
            default -> "1234567890123";
          };
    };
  }

  record Operation(
      String path,
      String method,
      Map<String, Object> permissions,
      Map<String, String> queryParameters,
      Map<String, String> headers,
      Object body) {

    static Operation of(String path, String method, Map<String, Object> definition) {
      var query = new LinkedHashMap<String, String>();
      var headers = new LinkedHashMap<String, String>();
      if (definition.get("parameters") instanceof List<?> parameters) {
        for (Object item : parameters) {
          Map<String, Object> parameter = asMap(item);
          if (Boolean.TRUE.equals(parameter.get("required"))) {
            String value = String.valueOf(sample(child(parameter, "schema")));
            switch ((String) parameter.get("in")) {
              case "query" -> query.put((String) parameter.get("name"), value);
              case "header" -> headers.put((String) parameter.get("name"), value);
              default -> {}
            }
          }
        }
      }
      Object body = null;
      if (definition.get("requestBody") != null) {
        Map<String, Object> content = child(child(definition, "requestBody"), "content");
        body = sample(child(child(content, "application/json"), "schema"));
      }
      return new Operation(path, method, child(definition, "x-permissions"), query, headers, body);
    }

    @Override
    public String toString() {
      return method + " " + path;
    }
  }
}
