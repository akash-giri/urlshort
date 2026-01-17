package com.infracloud.url_shortener.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.infracloud.url_shortener.model.ShortenRequest;
import com.infracloud.url_shortener.service.UrlShortenerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(UrlShortenerController.class)
class UrlShortenerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UrlShortenerService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testShortenEndpoint() throws Exception {
        ShortenRequest request = new ShortenRequest("https://test.com");
        when(service.shortenUrl("https://test.com")).thenReturn("abc12345");

        mockMvc.perform(post("/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortUrl").value("http://localhost:8080/abc12345"));
    }

    @Test
    void testRedirectSuccess() throws Exception {
        when(service.getOriginalUrl("abc12345")).thenReturn("https://test.com");

        mockMvc.perform(get("/abc12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "https://test.com"));
    }

    @Test
    void testRedirectNotFound() throws Exception {
        when(service.getOriginalUrl("unknown")).thenReturn(null);

        mockMvc.perform(get("/unknown"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testMetricsEndpoint() throws Exception {
        when(service.getTop3Domains()).thenReturn(Arrays.asList("google.com: 5", "yahoo.com: 2"));

        mockMvc.perform(get("/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("google.com: 5"))
                .andExpect(jsonPath("$.length()").value(2));
    }
}