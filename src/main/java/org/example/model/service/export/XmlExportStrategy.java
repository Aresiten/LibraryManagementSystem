package org.example.model.service.export;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;

public class XmlExportStrategy<T> implements ExportStrategy<T> {

    private final XmlMapper xmlMapper;

    public XmlExportStrategy() {
        this.xmlMapper = new XmlMapper();
        this.xmlMapper.registerModule(new JavaTimeModule());
        this.xmlMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public String export(List<T> entities) {
        try {
            return xmlMapper
                    .writer()
                    .withRootName("items")
                    .withDefaultPrettyPrinter()
                    .writeValueAsString(entities);
        } catch (Exception e) {
            throw new RuntimeException("Failed to export as XML", e);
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