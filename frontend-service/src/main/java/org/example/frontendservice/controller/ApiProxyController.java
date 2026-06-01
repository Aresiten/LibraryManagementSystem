package org.example.frontendservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiProxyController {

    private static final Set<String> HOP_BY_HOP_HEADERS = new HashSet<>(Arrays.asList(
            "connection", "keep-alive", "proxy-authenticate", "proxy-authorization",
            "te", "trailer", "transfer-encoding", "upgrade", "host", "content-length"
    ));

    private final RestTemplate restTemplate;

    @Value("${frontend.api-gateway-url:http://api-gateway:8080}")
    private String apiGatewayUrl;

    @GetMapping("/**")
    public ResponseEntity<byte[]> get(HttpServletRequest request,
                                      @RequestParam MultiValueMap<String, String> queryParams,
                                      @RequestHeader HttpHeaders headers) {
        return proxy(request, queryParams, headers, null, HttpMethod.GET);
    }

    @PostMapping("/**")
    public ResponseEntity<byte[]> post(HttpServletRequest request,
                                       @RequestParam MultiValueMap<String, String> queryParams,
                                       @RequestHeader HttpHeaders headers,
                                       @RequestBody(required = false) byte[] body) {
        return proxy(request, queryParams, headers, body, HttpMethod.POST);
    }

    @PutMapping("/**")
    public ResponseEntity<byte[]> put(HttpServletRequest request,
                                      @RequestParam MultiValueMap<String, String> queryParams,
                                      @RequestHeader HttpHeaders headers,
                                      @RequestBody(required = false) byte[] body) {
        return proxy(request, queryParams, headers, body, HttpMethod.PUT);
    }

    @PatchMapping("/**")
    public ResponseEntity<byte[]> patch(HttpServletRequest request,
                                        @RequestParam MultiValueMap<String, String> queryParams,
                                        @RequestHeader HttpHeaders headers,
                                        @RequestBody(required = false) byte[] body) {
        return proxy(request, queryParams, headers, body, HttpMethod.PATCH);
    }

    @DeleteMapping("/**")
    public ResponseEntity<byte[]> delete(HttpServletRequest request,
                                         @RequestParam MultiValueMap<String, String> queryParams,
                                         @RequestHeader HttpHeaders headers,
                                         @RequestBody(required = false) byte[] body) {
        return proxy(request, queryParams, headers, body, HttpMethod.DELETE);
    }

    private ResponseEntity<byte[]> proxy(HttpServletRequest request,
                                         MultiValueMap<String, String> queryParams,
                                         HttpHeaders incomingHeaders,
                                         byte[] body,
                                         HttpMethod method) {
        String fullPath = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        URI targetUri = UriComponentsBuilder
                .fromHttpUrl(apiGatewayUrl)
                .path(fullPath)
                .queryParams(queryParams)
                .build(true)
                .toUri();

        HttpHeaders outboundHeaders = new HttpHeaders();
        for (Map.Entry<String, java.util.List<String>> entry : incomingHeaders.entrySet()) {
            if (!HOP_BY_HOP_HEADERS.contains(entry.getKey().toLowerCase())) {
                outboundHeaders.put(entry.getKey(), entry.getValue());
            }
        }

        HttpEntity<byte[]> entity = new HttpEntity<>(body, outboundHeaders);
        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(targetUri, method, entity, byte[].class);
            return copyResponse(response);
        } catch (HttpStatusCodeException ex) {
            HttpHeaders responseHeaders = copyHeaders(ex.getResponseHeaders());
            return ResponseEntity.status(ex.getRawStatusCode())
                    .headers(responseHeaders)
                    .body(ex.getResponseBodyAsByteArray());
        }
    }

    private ResponseEntity<byte[]> copyResponse(ResponseEntity<byte[]> response) {
        return ResponseEntity.status(response.getStatusCode())
                .headers(copyHeaders(response.getHeaders()))
                .body(response.getBody());
    }

    private HttpHeaders copyHeaders(HttpHeaders headers) {
        HttpHeaders copied = new HttpHeaders();
        if (headers == null) {
            return copied;
        }
        for (Map.Entry<String, java.util.List<String>> entry : headers.entrySet()) {
            if (!HOP_BY_HOP_HEADERS.contains(entry.getKey().toLowerCase())) {
                copied.put(entry.getKey(), entry.getValue());
            }
        }
        return copied;
    }
}
