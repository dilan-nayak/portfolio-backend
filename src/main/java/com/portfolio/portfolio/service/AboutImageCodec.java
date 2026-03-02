package com.portfolio.portfolio.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Encodes/decodes About image URL lists inside the existing single text column.
 * Supports legacy single-string values and new JSON array values.
 */
public final class AboutImageCodec {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private AboutImageCodec() {
    }

    public static List<String> decode(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }

        String trimmed = raw.trim();
        if (trimmed.startsWith("[")) {
            try {
                List<String> parsed = MAPPER.readValue(trimmed, new TypeReference<>() {
                });
                return normalize(parsed);
            } catch (Exception ignored) {
                // Fall through to legacy handling.
            }
        }

        return normalize(List.of(trimmed));
    }

    public static String encode(List<String> urls) {
        List<String> normalized = normalize(urls);
        if (normalized.isEmpty()) {
            return "";
        }
        if (normalized.size() == 1) {
            return normalized.get(0);
        }
        try {
            return MAPPER.writeValueAsString(normalized);
        } catch (Exception ex) {
            // Fallback to first valid value instead of failing the request.
            return normalized.get(0);
        }
    }

    private static List<String> normalize(List<String> urls) {
        if (urls == null) {
            return List.of();
        }
        return urls.stream()
                .map(item -> item == null ? "" : item.trim())
                .filter(item -> !item.isEmpty())
                .toList();
    }
}
