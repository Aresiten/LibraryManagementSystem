package org.example.model.service.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;

/**
 * JSON export strategy implementation.
 * Exports entities as a JSON array.
 */
public class JsonExportStrategy<T> implements ExportStrategy<T> {

    private final ObjectMapper objectMapper;

    public JsonExportStrategy() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String export(List<T> entities) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(entities);
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to export as JSON: " + e.getMessage());
            return "[]";
        }
    }

    @Override
    public String getFileExtension() {
        return "json";
    }

    @Override
    public String getMimeType() {
        return "application/json";
    }
}
