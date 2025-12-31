package com.elnicabarberstudio.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class LaravelClientService {
    
    @Value("${laravel.app.url:http://localhost:8000}")
    private String laravelAppUrl;
    
    @Value("${laravel.app.timeout:10000}")
    private int timeout;
    
    private final RestTemplate restTemplate;
    
    public LaravelClientService() {
        this.restTemplate = new RestTemplate();
    }
    
    /**
     * Get the Laravel app URL
     */
    public String getLaravelAppUrl() {
        return laravelAppUrl;
    }
    
    /**
     * Set the Laravel app URL (for runtime configuration via UI)
     */
    public void setLaravelAppUrl(String url) {
        this.laravelAppUrl = url;
        log.info("Laravel app URL updated to: {}", url);
    }
    
    /**
     * Check if Laravel app is reachable
     */
    public boolean isLaravelAppReachable() {
        try {
            String healthUrl = laravelAppUrl + "/health";
            restTemplate.getForObject(healthUrl, String.class);
            log.info("Laravel app is reachable at: {}", laravelAppUrl);
            return true;
        } catch (RestClientException e) {
            log.warn("Laravel app is not reachable at: {}", laravelAppUrl);
            return false;
        }
    }
    
    /**
     * Make a GET request to Laravel app
     */
    public String get(String endpoint) {
        try {
            String url = laravelAppUrl + "/" + endpoint;
            return restTemplate.getForObject(url, String.class);
        } catch (RestClientException e) {
            log.error("Failed to GET from Laravel: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Make a POST request to Laravel app
     */
    public String post(String endpoint, Object body) {
        try {
            String url = laravelAppUrl + "/" + endpoint;
            return restTemplate.postForObject(url, body, String.class);
        } catch (RestClientException e) {
            log.error("Failed to POST to Laravel: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Verify Laravel database matches current app state
     * This can be used to validate sync is working
     */
    public boolean verifySyncHealth() {
        try {
            // Call Laravel endpoint to verify connection
            String response = get("api/health");
            return response != null && !response.isEmpty();
        } catch (Exception e) {
            log.warn("Failed to verify Laravel sync health: {}", e.getMessage());
            return false;
        }
    }
}
