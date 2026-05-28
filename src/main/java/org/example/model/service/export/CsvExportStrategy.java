package org.example.model.service.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

/**
 * CSV export strategy implementation.
 * Exports entities as comma-separated values with headers.
 */
public class CsvExportStrategy<T> implements ExportStrategy<T> {

    private final ObjectMapper objectMapper;

    public CsvExportStrategy() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String export(List<T> entities) {
        if (entities == null || entities.isEmpty()) {
            return "";
        }

        try {
            StringWriter sw = new StringWriter();

            // Get first entity to determine headers
            T firstEntity = entities.get(0);
            Map<String, Object> firstMap = objectMapper.convertValue(firstEntity, Map.class);

            // Create CSV printer with headers
            CSVPrinter printer = new CSVPrinter(sw, CSVFormat.DEFAULT
                    .withHeader(firstMap.keySet().toArray(new String[0])));

            // Write all entities as rows
            for (T entity : entities) {
                Map<String, Object> map = objectMapper.convertValue(entity, Map.class);
                printer.printRecord(map.values());
            }

            printer.flush();
            return sw.toString();

        } catch (Exception e) {
            System.err.println("[ERROR] Failed to export as CSV: " + e.getMessage());
            return "";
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
