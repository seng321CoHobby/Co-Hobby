package com.cohobby.support;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.yaml.snakeyaml.Yaml;

/**
 * Reads api/openapi.yaml, so tests check the contract itself instead of a copy of it: the
 * operations and their security, and the Problem schema. Tests run from backend/, so the file
 * is at ../api/openapi.yaml.
 */
public final class OpenApiContract {

    private static final Path SPEC = Path.of("..", "api", "openapi.yaml");
    private static final List<String> METHODS = List.of("get", "post", "put", "patch", "delete");

    /**
     * One operation of the contract. {@code secured} is false for {@code security: []};
     * {@code ownerOnly} is true when it documents a 403 response.
     */
    public record Operation(String method, String path, String operationId, boolean secured, boolean ownerOnly) {

        /** The path with every {param} replaced by a random UUID, relative to /api/v1. */
        public String samplePath() {
            return path.replaceAll("\\{[^}]+}", UUID.randomUUID().toString());
        }

        @Override
        public String toString() {
            return method.toUpperCase() + " " + path + " (" + operationId + ")";
        }
    }

    /** The Problem schema: its property names with their types, and the required ones. */
    public record ProblemSchema(Map<String, String> propertyTypes, List<String> required) {
    }

    private OpenApiContract() {
    }

    public static List<Operation> operations() {
        Map<String, Object> spec = load();
        boolean securedByDefault = spec.get("security") instanceof List<?> list && !list.isEmpty();
        List<Operation> operations = new ArrayList<>();
        map(spec.get("paths")).forEach((path, item) -> map(item).forEach((method, op) -> {
            if (!METHODS.contains(method)) {
                return;
            }
            Map<String, Object> operation = map(op);
            Object security = operation.get("security");
            boolean secured = security == null ? securedByDefault : !((List<?>) security).isEmpty();
            boolean ownerOnly = map(operation.get("responses")).containsKey("403");
            operations.add(new Operation(method, path, (String) operation.get("operationId"), secured, ownerOnly));
        }));
        return operations;
    }

    public static List<Operation> securedOperations() {
        return operations().stream().filter(Operation::secured).toList();
    }

    @SuppressWarnings("unchecked")
    public static ProblemSchema problemSchema() {
        Map<String, Object> problem = map(map(map(load().get("components")).get("schemas")).get("Problem"));
        Map<String, String> types = new java.util.LinkedHashMap<>();
        map(problem.get("properties")).forEach((name, schema) -> types.put(name, (String) map(schema).get("type")));
        return new ProblemSchema(types, (List<String>) problem.get("required"));
    }

    private static Map<String, Object> load() {
        if (!Files.exists(SPEC)) {
            throw new IllegalStateException("api/openapi.yaml not found at " + SPEC.toAbsolutePath()
                    + "; run the tests from the backend/ folder");
        }
        try (InputStream in = Files.newInputStream(SPEC)) {
            return new Yaml().load(in);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read " + SPEC, ex);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value) {
        return value == null ? Map.of() : (Map<String, Object>) value;
    }
}
