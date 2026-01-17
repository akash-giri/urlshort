package com.infracloud.url_shortener.service;

import com.infracloud.url_shortener.repository.InMemoryUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class UrlShortenerServiceTest {

    private UrlShortenerService service;
    private InMemoryUrlRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUrlRepository();
        service = new UrlShortenerService(repository);
    }

    @Test
    void testShortenUrlAndIdempotency() {
        String url = "https://www.google.com/search";
        String code1 = service.shortenUrl(url);
        String code2 = service.shortenUrl(url);

        assertNotNull(code1);
        assertEquals(8, code1.length());
        assertEquals(code1, code2, "Same URL must return the same code");
    }

    @Test
    void testGetOriginalUrl() {
        String url = "https://github.com";
        String code = service.shortenUrl(url);
        assertEquals(url, service.getOriginalUrl(code));
    }

    @Test
    void testDomainExtraction() {
        // Test with www
        service.shortenUrl("https://www.youtube.com/watch");
        // Test without www
        service.shortenUrl("https://infracloud.io/jobs");
        // Test invalid URL for exception coverage
        service.shortenUrl("not-a-url");

        List<String> metrics = service.getTop3Domains();
        assertTrue(metrics.stream().anyMatch(m -> m.contains("youtube.com")));
        assertTrue(metrics.stream().anyMatch(m -> m.contains("infracloud.io")));
        assertTrue(metrics.stream().anyMatch(m -> m.contains("invalid.domain")));
    }

    @Test
    void testTop3MetricsSorting() {
        // 4 for Udemy
        for(int i=0; i<4; i++) service.shortenUrl("https://udemy.com/" + i);
        // 3 for Google
        for(int i=0; i<3; i++) service.shortenUrl("https://google.com/" + i);
        // 2 for Wiki
        for(int i=0; i<2; i++) service.shortenUrl("https://wikipedia.org/" + i);
        // 1 for Stack
        service.shortenUrl("https://stackoverflow.com/1");

        List<String> top3 = service.getTop3Domains();

        assertEquals(3, top3.size());
        assertTrue(top3.get(0).contains("udemy.com: 4"));
        assertTrue(top3.get(1).contains("google.com: 3"));
        assertTrue(top3.get(2).contains("wikipedia.org: 2"));
        // stackoverflow should be excluded (limit 3)
        assertFalse(top3.stream().anyMatch(s -> s.contains("stackoverflow")));
    }
}