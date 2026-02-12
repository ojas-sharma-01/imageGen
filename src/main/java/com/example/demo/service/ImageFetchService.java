package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;

@Slf4j
@Component
public class ImageFetchService {
    private final RestTemplate restTemplate = new RestTemplate();

    public byte[] downloadImage(String url) {
        RestTemplate rt = new RestTemplate();
        log.info("downloading from ${}", url);
        ResponseEntity<byte[]> resp;

        try {
            resp = rt.getForEntity(url, byte[].class);
        } catch (Exception e) {
            log.info("Failed to download image from URL");
            return null;
        }

        return resp.getBody();
    }

    public byte[] removeBackgroundFromImageBytes(byte[] imageBytes) {
        String rembgUrl = "http://localhost:7000/api/remove";

        ByteArrayResource resource = new ByteArrayResource(imageBytes) {
            @Override
            public String getFilename() {
                return "image.jpg";
            }
        };

        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        HttpEntity<ByteArrayResource> filePart = new HttpEntity<>(resource, fileHeaders);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", filePart);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<byte[]> response = restTemplate.postForEntity(rembgUrl, request, byte[].class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            log.info("rembg failed: " + response.getStatusCode());
            return null;
        }

        return response.getBody();
    }
}
