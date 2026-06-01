package org.example.model.service.export;

import java.util.List;

/**
 * Strategy pattern interface for exporting entity lists in different formats.
 *
 * Design Pattern: Strategy
 * - Define a family of export algorithms (JSON, XML, CSV)
 * - Encapsulate each one in a separate class
 * - Make them interchangeable
 * - Let the client choose the format at runtime
 *
 * This pattern supports Assignment 2 requirement for domain resource export
 * in multiple formats.
 */
public interface ExportStrategy<T> {

    /**
     * Export a list of entities to the specified format
     * @param entities list of entities to export
     * @return formatted string representation
     */
    String export(List<T> entities);

    /**
     * Get the file extension for this export format
     * @return file extension (e.g., "json", "xml", "csv")
     */
    String getFileExtension();

    /**
     * Get the MIME type for this export format
     * @return MIME type (e.g., "application/json")
     */
    String getMimeType();
}
