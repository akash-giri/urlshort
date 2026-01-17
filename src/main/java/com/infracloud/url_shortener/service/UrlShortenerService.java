package com.infracloud.url_shortener.service;

import com.infracloud.url_shortener.repository.InMemoryUrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UrlShortenerService {
    private final InMemoryUrlRepository repository;

    @Autowired
    public UrlShortenerService(InMemoryUrlRepository repository) {
        this.repository = repository;
    }

    public String shortenUrl(String originalUrl) {
        String domain = extractDomain(originalUrl);
        return repository.saveIfAbsent(originalUrl, domain, () -> 
            UUID.randomUUID().toString().substring(0, 8));
    }

    public List<String> getTop3Domains() {
        // Sort, Limit, and Map
        return repository.getMetrics().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.toList());
    }

    private String extractDomain(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();

            // Handle null host (invalid URLs)
            if (host == null) {
                return "invalid.domain";
            }
            return host.startsWith("www.") ? host.substring(4) : host;
        } catch (URISyntaxException e) {
            return "invalid.domain";
        }
    }

    public String getOriginalUrl(String code) {
        return repository.getUrl(code);
    }
}