package org.example.model.service.export;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import java.util.List;

/**
 * XML export strategy implementation.
 * Exports entities as an XML document.
 */
public class XmlExportStrategy<T> implements ExportStrategy<T> {

    private final XmlMapper xmlMapper;

    public XmlExportStrategy() {
        this.xmlMapper = new XmlMapper();
    }

    @Override
    public String export(List<T> entities) {
        try {
            // Wrap in a root element for valid XML
            return "<items>" +
                    entities.stream()
                    .map(this::toXml)
                    .reduce("", String::concat) +
                    "</items>";
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to export as XML: " + e.getMessage());
            return "<items></items>";
        }
    }

    private String toXml(T entity) {
        try {
            return xmlMapper.writeValueAsString(entity);
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public String getFileExtension() {
        return "xml";
    }

    @Override
    public String getMimeType() {
        return "application/xml";
    }
}
