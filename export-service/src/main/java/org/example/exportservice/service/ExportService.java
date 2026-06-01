package org.example.exportservice.service;

import lombok.RequiredArgsConstructor;
import org.example.exportservice.service.export.CsvExportStrategy;
import org.example.exportservice.service.export.ExportStrategy;
import org.example.exportservice.service.export.JsonExportStrategy;
import org.example.exportservice.service.export.XmlExportStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {
    private final RestTemplate restTemplate;

    @Value("${services.book.url:http://localhost:8081}")
    private String bookServiceUrl;

    @Value("${services.loan.url:http://localhost:8082}")
    private String loanServiceUrl;

    @Value("${services.member.url:http://localhost:8083}")
    private String memberServiceUrl;

    public ExportResult exportResource(String resource, String format) {
        Object[] data = fetchData(resource);
        List<Object> items = Arrays.asList(data);
        ExportStrategy<Object> strategy = strategyFor(format);
        return new ExportResult(strategy.export(items), strategy.getMimeType(), resource + "." + strategy.getFileExtension());
    }

    private Object[] fetchData(String resource) {
        String url;
        switch (resource.toLowerCase()) {
            case "books": url = bookServiceUrl + "/api/books"; break;
            case "loans": url = loanServiceUrl + "/api/loans"; break;
            case "members": url = memberServiceUrl + "/api/members"; break;
            default: throw new IllegalArgumentException("Unsupported export resource: " + resource);
        }
        Object[] result = restTemplate.getForObject(url, Object[].class);
        return result != null ? result : new Object[0];
    }

    private ExportStrategy<Object> strategyFor(String format) {
        switch (format.toLowerCase()) {
            case "json": return new JsonExportStrategy<>();
            case "xml": return new XmlExportStrategy<>();
            case "csv": return new CsvExportStrategy<>();
            default: throw new IllegalArgumentException("Unsupported export format: " + format);
        }
    }

    public static class ExportResult {
        private final String content;
        private final String mimeType;
        private final String filename;

        public ExportResult(String content, String mimeType, String filename) {
            this.content = content;
            this.mimeType = mimeType;
            this.filename = filename;
        }

        public String getContent() { return content; }
        public String getMimeType() { return mimeType; }
        public String getFilename() { return filename; }
    }
}
