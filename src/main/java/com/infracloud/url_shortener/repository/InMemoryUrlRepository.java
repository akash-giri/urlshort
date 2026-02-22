package com.infracloud.url_shortener.repository;

import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Repository
public class InMemoryUrlRepository {
    private final Map<String, String> urlToCode = new ConcurrentHashMap<>();
    private final Map<String, String> codeToUrl = new ConcurrentHashMap<>();
    private final Map<String, Integer> domainMetrics = new ConcurrentHashMap<>();

    private final Set<String> blacklistDomains =  ConcurrentHashMap.newKeySet();

    public String saveIfAbsent(String url, String domain, Supplier<String> codeGenerator) {
        // Check if URL already exists
        if (urlToCode.containsKey(url)) {
            return urlToCode.get(url);
        }

        // Generate new code and update maps
        String newCode = codeGenerator.get();
        urlToCode.put(url, newCode);
        codeToUrl.put(newCode, url);

        // Update Domain Metrics
        domainMetrics.merge(domain, 1, Integer::sum);

        return newCode;
    }

    public String getUrl(String code) {
        return codeToUrl.get(code);
    }

    public Map<String, Integer> getMetrics() {
        return domainMetrics;
    }

    public void addBlackList(String domain){
        blacklistDomains.add(domain.toLowerCase());
    }

    public boolean isBlackListed(String domain){
        System.out.println(blacklistDomains);
        return blacklistDomains.contains(domain.toLowerCase());
    }
}