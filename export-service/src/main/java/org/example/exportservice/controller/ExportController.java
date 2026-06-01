package org.example.exportservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.exportservice.service.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exports")
@RequiredArgsConstructor
public class ExportController {
    private final ExportService exportService;

    @GetMapping("/{resource}")
    public ResponseEntity<String> export(@PathVariable String resource, @RequestParam(defaultValue = "json") String format) {
        ExportService.ExportResult result = exportService.exportResource(resource, format);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(result.getMimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.getFilename() + "\"")
                .body(result.getContent());
    }
}
