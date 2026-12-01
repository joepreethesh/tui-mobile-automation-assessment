package com.ui.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TestDataReader {

    private static final Logger LOGGER = LogManager.getLogger(TestDataReader.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    public static JsonNode load(String source, List<String> criteria) {
        source = source.trim().toLowerCase(Locale.ROOT);
        if (!source.matches("[a-z][a-z0-9]*")) {
            throw new IllegalArgumentException("Invalid test data source: " + source);
        }

        String path = "testdata/" + source + ".json";
        Set<String> requested = normalize(criteria);
        LOGGER.debug("Requested criteria: {}", requested);
        LOGGER.debug("Reading test data file: {}", path);
        try (InputStream in = TestDataReader.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing data file: " + path);
            }
            JsonNode records = MAPPER.readTree(in);
            if (records == null || !records.isArray()) {
                throw new IllegalStateException(path + " must contain a JSON array");
            }
            List<JsonNode> matches = new ArrayList<>();

            for (JsonNode record : records) {
                JsonNode labels = record.path("criteria");
                if (!labels.isArray()) {
                    throw new IllegalStateException("Record missing criteria array in " + path);
                }

                List<String> recordCriteria = new ArrayList<>();
                for (JsonNode label : labels) {
                    if (!label.isTextual()) {
                        throw new IllegalStateException(
                                "Criteria must contain only text values in " + path);
                    }
                    recordCriteria.add(label.asText());
                }
                Set<String> normalized = normalize(recordCriteria);
                if (normalized.equals(requested)) {
                    matches.add(record);
                }
            }

            LOGGER.debug("Number of matching records: {}", matches.size());
            if (matches.size() != 1) {
                throw new IllegalStateException("Expected exactly one record for " + source
                        + " criteria " + requested + ", found " + matches.size());
            }

            LOGGER.debug("Test data record selected successfully");
            return matches.get(0).deepCopy();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Unable to read " + path, e);
        }
    }

    private static Set<String> normalize(Collection<String> values) {
        Set<String> result = new LinkedHashSet<>();
        for (String value : values) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("Criteria cannot contain null or empty values");
            }
            result.add(value.trim().toLowerCase(Locale.ROOT));
        }
        if (result.size() != values.size()) {
            throw new IllegalArgumentException("Duplicate criteria: " + values);
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException("Criteria cannot be empty");
        }
        return result;
    }
}