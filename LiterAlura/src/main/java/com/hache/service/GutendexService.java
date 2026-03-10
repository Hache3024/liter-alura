package com.hache.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hache.client.ApiClient;
import com.hache.models.GutendexResponse;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@Service
public class GutendexService {
    private static final String BASE_URL = "https://gutendex.com/books/?search=";

    private final ApiClient apiClient;
    private final ObjectMapper objectMapper;

    public GutendexService(ApiClient apiClient) {
        this.apiClient = apiClient;
        this.objectMapper = new ObjectMapper();
    }

    public HttpResponse<String> buscarRawPorTitulo(String titulo) {
        String terminoCodificado = encode(titulo);
        String url = BASE_URL + terminoCodificado;
        return apiClient.get(url);
    }

    public GutendexResponse parsearRespuesta(String json) {
        try {
            return objectMapper.readValue(json, GutendexResponse.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("No se pudo parsear la respuesta JSON de Gutendex", e);
        }
    }

    private String encode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("No se pudo codificar el parámetro de búsqueda", e);
        }
    }
}
