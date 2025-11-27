package academy.logger.io.reader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.stream.Stream;

public class RemoteFileReader implements FileContentReader {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);

    private final HttpClient client =
            HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();

    @Override
    public Stream<String> read(String path) throws IOException {
        Objects.requireNonNull(path, "Remote URL must not be null");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(path))
                .timeout(REQUEST_TIMEOUT)
                .GET()
                .build();

        HttpResponse<Stream<String>> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofLines());
        } catch (java.net.http.HttpTimeoutException e) {
            throw new IllegalArgumentException("Request timed out: " + path, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Remote request interrupted", e);
        } catch (Exception e) {
            throw new IOException("Failed to download from " + path, e);
        }

        if (response.statusCode() == 404) {
            throw new IllegalArgumentException("Remote file not found (404): " + path);
        }
        if (response.statusCode() != 200) {
            throw new IOException("Server returned error: " + response.statusCode() + " for " + path);
        }

        Stream<String> originalLines = response.body();
        return originalLines.onClose(originalLines::close);
    }
}
