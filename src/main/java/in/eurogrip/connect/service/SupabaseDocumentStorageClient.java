package in.eurogrip.connect.service;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SupabaseDocumentStorageClient {

    private static final Pattern STORAGE_PATH = Pattern.compile(
            "shops/[0-9a-f-]{36}/[0-9a-f-]{36}\\.(pdf|png|jpg|jpeg)");

    private final RestClient restClient;
    private final String baseUrl;
    private final String bucket;
    private final String serviceRoleKey;

    public SupabaseDocumentStorageClient(
            @Value("${app.supabase.url:}") String supabaseUrl,
            @Value("${app.supabase.storage.bucket:eurogrip-documents}") String bucket,
            @Value("${app.supabase.storage.service-role-key:}") String serviceRoleKey) {
        this.baseUrl = normalizeBaseUrl(supabaseUrl);
        this.bucket = bucket.trim();
        this.serviceRoleKey = serviceRoleKey.trim();
        if (!this.bucket.isEmpty() && !this.bucket.matches("[a-z0-9][a-z0-9_-]{0,62}")) {
            throw new IllegalArgumentException("The Supabase Storage bucket name is invalid.");
        }
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(60000);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    public boolean isConfigured() {
        return !baseUrl.isBlank() && !bucket.isBlank() && !serviceRoleKey.isBlank();
    }

    public void upload(String path, byte[] contents, String contentType) {
        requireConfigured();
        try {
            restClient.post()
                    .uri(objectUri(path))
                    .headers(this::addAuthorization)
                    .header("x-upsert", "false")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(contents)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw storageFailure(exception);
        }
    }

    public byte[] download(String path) {
        requireConfigured();
        try {
            byte[] contents = restClient.get()
                    .uri(objectUri(path))
                    .headers(this::addAuthorization)
                    .retrieve()
                    .body(byte[].class);
            if (contents == null) {
                throw storageFailure(null);
            }
            return contents;
        } catch (RestClientException exception) {
            throw storageFailure(exception);
        }
    }

    public void delete(String path) {
        requireConfigured();
        try {
            restClient.method(HttpMethod.DELETE)
                    .uri(bucketUri())
                    .headers(this::addAuthorization)
                    .body(Map.of("prefixes", List.of(path)))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw storageFailure(exception);
        }
    }

    private URI objectUri(String path) {
        if (!STORAGE_PATH.matcher(path).matches()) {
            throw new IllegalArgumentException("The Supabase Storage object path is invalid.");
        }
        return URI.create(baseUrl + "/storage/v1/object/" + bucket + "/" + path);
    }

    private URI bucketUri() {
        return URI.create(baseUrl + "/storage/v1/object/" + bucket);
    }

    private static String normalizeBaseUrl(String value) {
        String normalized = value.trim().replaceAll("/+$", "");
        if (!normalized.isBlank()) {
            URI uri = URI.create(normalized);
            if (uri.getHost() == null || !("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))) {
                throw new IllegalArgumentException("The Supabase URL must be an absolute HTTP or HTTPS URL.");
            }
        }
        return normalized;
    }

    private void addAuthorization(HttpHeaders headers) {
        headers.setBearerAuth(serviceRoleKey);
        headers.set("apikey", serviceRoleKey);
    }

    private void requireConfigured() {
        if (!isConfigured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "vault.storageUnavailable");
        }
    }

    private static ResponseStatusException storageFailure(Throwable cause) {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "vault.storageFailed", cause);
    }
}
