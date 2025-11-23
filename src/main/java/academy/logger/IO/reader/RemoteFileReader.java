package academy.logger.IO.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RemoteFileReader implements FileContentReader {

    private final HttpClient client = HttpClient.newHttpClient();

    public Map<String, List<String>> read(List<ResolvedPath> resolved) throws IOException {
        String path = resolved.getFirst().path();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(path))
            .GET()
            .build();

        HttpResponse<String> response;

        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Remote request interrupted");
        }

        if (response.statusCode() == 404) {
            throw new IOException("Remote file not found (404): " + path);
        }

        if (response.statusCode() != 200) {
            throw new IOException("Failed to fetch remote file: " + response.statusCode());
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new StringReader(response.body()))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }

        String fileName = Paths.get(URI.create(path).getPath()).getFileName().toString();

        Map<String, List<String>> result = new HashMap<>();
        result.put(fileName, lines);

        return result;
    }
}

