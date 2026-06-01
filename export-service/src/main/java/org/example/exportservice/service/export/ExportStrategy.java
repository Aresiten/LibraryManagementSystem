package org.example.exportservice.service.export;

import java.util.List;

public interface ExportStrategy<T> {
    String export(List<T> entities);
    String getFileExtension();
    String getMimeType();
}
