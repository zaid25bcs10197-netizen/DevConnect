package com.devconnect.DevConnectB.service.Impl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

/** Shared validation and JSON-patch field application helpers for service implementations. */
final class PatchHelper {

    private PatchHelper() {
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
        return value.trim();
    }

    static void applyNullableString(JsonNode node, String fieldName, Consumer<String> setter) {
        if (node == null) {
            return;
        }
        if (node.isNull()) {
            setter.accept(null);
            return;
        }
        if (!node.isString()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must be a string or null");
        }
        setter.accept(node.asString());
    }

    static void applyRequiredString(JsonNode node, String fieldName, Consumer<String> setter) {
        if (node == null) {
            return;
        }
        if (node.isNull() || !node.isString() || node.asString().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " cannot be null or blank");
        }
        setter.accept(node.asString().trim());
    }

    static void applyStringList(JsonNode node, String fieldName, Consumer<List<String>> setter) {
        if (node == null) {
            return;
        }
        if (node.isNull()) {
            setter.accept(null);
            return;
        }
        if (!node.isArray()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must be an array of strings or null");
        }
        List<String> values = new ArrayList<>();
        for (JsonNode item : node) {
            if (!item.isString()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " elements must be strings");
            }
            values.add(item.asString());
        }
        setter.accept(values);
    }
}
