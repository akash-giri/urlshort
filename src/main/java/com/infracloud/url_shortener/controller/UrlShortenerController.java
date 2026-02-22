package com.infracloud.url_shortener.controller;

import com.infracloud.url_shortener.model.ShortenRequest;
import com.infracloud.url_shortener.model.ShortenResponse;
import com.infracloud.url_shortener.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
public class UrlShortenerController {

    @Autowired
    private UrlShortenerService service;

    // Shorten API
    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponse> shorten(@RequestBody ShortenRequest request) {
        String code = service.shortenUrl(request.getUrl());
        return ResponseEntity.ok(new ShortenResponse("http://localhost:8080/" + code));
    }

    @PostMapping("/blacklist")
    public ResponseEntity<String> blackList(@RequestBody String domain){
        service.blacklistDomain(domain);
        return ResponseEntity.ok("Domain "+ domain + "has been blacklisted");
    }

    // Redirection API
    @GetMapping("/{code}")
    public void redirect(@PathVariable String code, HttpServletResponse response) throws IOException {
        String url = service.getOriginalUrl(code);
        if (url != null) {
            response.sendRedirect(url);
        } else {
            response.sendError(404, "Short URL not found");
        }
    }

    // Metrics API
    @GetMapping("/metrics")
    public ResponseEntity<List<String>> getMetrics() {
        return ResponseEntity.ok(service.getTop3Domains());
    }
}