package academy.logger.IO.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class RemoteFileReader implements FileContentReader {

    private final HttpClient client = HttpClient.newHttpClient();

    public List<String> read(String path) throws IOException {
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

        return lines;
    }
}

