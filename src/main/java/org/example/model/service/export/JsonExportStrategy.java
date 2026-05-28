package org.example.model.service.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;

public class JsonExportStrategy<T> implements ExportStrategy<T> {

    private final ObjectMapper objectMapper;

    public JsonExportStrategy() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public String export(List<T> entities) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(entities);
        } catch (Exception e) {
            throw new RuntimeException("Failed to export as JSON", e);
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