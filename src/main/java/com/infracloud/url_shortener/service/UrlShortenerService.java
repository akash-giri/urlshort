package com.infracloud.url_shortener.service;

import com.infracloud.url_shortener.repository.InMemoryUrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class UrlShortenerService {
    private final InMemoryUrlRepository repository;
    private static final String ALLOWED_CHARACTERS="0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVEXYZ";
    private final AtomicLong counter  = new AtomicLong(10000000);

    @Autowired
    public UrlShortenerService(InMemoryUrlRepository repository) {
        this.repository = repository;
    }


    public String shortenUrl(String originalUrl) {
        String domain = extractDomain(originalUrl);
        System.out.println(domain);
        if(repository.isBlackListed(domain)){
            throw new IllegalArgumentException("Domain " + domain + "is blacklisted and cannot be shortened");
        }
        return repository.saveIfAbsent(originalUrl, domain,()->{
                long id = counter.incrementAndGet();
        return encode(id);});
    }

    public void blacklistDomain(String domain){
        repository.addBlackList(domain);
    }

    public String encode(long id){
        StringBuilder shorturl = new StringBuilder();
        while(id>0){
            shorturl.append(ALLOWED_CHARACTERS.charAt((int)(id%62)));
            id/=62;
        }
        return shorturl.reverse().toString();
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