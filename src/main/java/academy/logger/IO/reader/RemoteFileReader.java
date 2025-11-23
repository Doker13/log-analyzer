package academy.logger.IO.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RemoteFileReader implements FileContentReader {

    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    private final HttpClient client =
            HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    public Map<String, List<String>> read(List<ResolvedPath> resolved) throws IOException {
        String path = resolved.getFirst().path();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(path))
                .timeout(TIMEOUT)
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (java.net.http.HttpTimeoutException e) {
            throw new IOException("Request timed out after " + TIMEOUT.toSeconds() + " seconds: " + path);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Remote request interrupted", e);
        } catch (Exception e) {
            throw new IOException("Failed to download file from " + path, e);
        }

        if (response.statusCode() == 404) {
            throw new IOException("Remote file not found (404): " + path);
        }
        if (response.statusCode() != 200) {
            throw new IOException("Server returned error: " + response.statusCode() + " for " + path);
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(Reader.of(response.body()))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }

        Path uriPath = Path.of(URI.create(path).getPath());
        String fileName = Objects.requireNonNullElse(uriPath.getFileName(), Path.of("remote_file"))
                .toString();

        Map<String, List<String>> result = new HashMap<>();
        result.put(fileName, lines);
        return result;
    }
}
