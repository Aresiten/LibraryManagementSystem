package org.example.model.service.export;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;

public class CsvExportStrategy<T> implements ExportStrategy<T> {

    private final CsvMapper csvMapper;

    public CsvExportStrategy() {
        this.csvMapper = new CsvMapper();
        this.csvMapper.registerModule(new JavaTimeModule());
        this.csvMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public String export(List<T> entities) {
        try {
            if (entities == null || entities.isEmpty()) {
                return "";
            }

            CsvSchema schema = csvMapper
                    .schemaFor(entities.get(0).getClass())
                    .withHeader();

            return csvMapper
                    .writer(schema)
                    .writeValueAsString(entities);

        } catch (Exception e) {
            throw new RuntimeException("Failed to export as CSV", e);
        }
    }

    @Override
    public String getFileExtension() {
        return "csv";
    }

    @Override
    public String getMimeType() {
        return "text/csv";
    }
}