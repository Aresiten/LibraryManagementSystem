package org.example.model.service;

import org.example.model.service.export.ExportStrategy;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generic export service using Strategy pattern for multiple export formats.
 *
 * Design Pattern: Strategy
 * - Allows selecting export format (JSON, XML, CSV) at runtime
 * - Each format is encapsulated in a separate strategy class
 * - Easy to add new export formats without modifying existing code
 *
 * This service supports Assignment 2 requirement:
 * - Domain resource export in JSON, XML, CSV formats
 * - Exports can be filtered or sorted before export
 * - Generated dynamically by the application
 * - Saves to application's temp directory with timestamped filename
 */
public class ExportService {

    private static final String EXPORT_DIRECTORY  =  System.getProperty("user.dir") + "/assets";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    /**
     * Export a list of entities using the specified strategy
     * @param entities list of entities to export
     * @param strategy export format strategy
     * @param entityName name of the entity being exported (for filename)
     * @return path to the generated export file
     */
    public static <T> String exportToFile(List<T> entities, ExportStrategy<T> strategy, String entityName) {
        try {
            // Create export directory if it doesn't exist
            File exportDir = new File(EXPORT_DIRECTORY);
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }

            // Generate filename with timestamp
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            String filename = entityName + "_" + timestamp + "." + strategy.getFileExtension();
            File exportFile = new File(exportDir, filename);

            // Export data
            String exportedData = strategy.export(entities);

            System.out.println("[DEBUG] Books to export: " + entities.size());
            System.out.println("[DEBUG] Exported data length: " + exportedData.length());

            // Write to file
            try (FileWriter writer = new FileWriter(exportFile)) {
                writer.write(exportedData);
            }

            System.out.println("[INFO] Export successful: " + exportFile.getAbsolutePath());
            return exportFile.getAbsolutePath();

        } catch (IOException e) {
            System.err.println("[ERROR] Failed to export to file: " + e.getMessage());
            return null;
        }
    }

    /**
     * Export a list of entities and return the content as string
     * @param entities list of entities to export
     * @param strategy export format strategy
     * @return exported content as string
     */
    public static <T> String exportToString(List<T> entities, ExportStrategy<T> strategy) {
        return strategy.export(entities);
    }

    /**
     * Get the export directory path
     * @return path to export directory
     */
    public static String getExportDirectory() {
        return EXPORT_DIRECTORY;
    }
}
