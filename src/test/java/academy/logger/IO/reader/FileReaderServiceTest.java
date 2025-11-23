package academy.logger.IO.reader;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class FileReaderServiceTest {

    private final FileReaderService service = new FileReaderService();

    @Test
    @DisplayName("read должен вернуть содержимое одного локального файла в виде Map с одним элементом")
    void read_shouldReturnSingleLocalFileContent(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("app.log");
        Files.write(file, List.of("line one", "line two", "line three"));

        // Act
        Map<String, List<String>> result = service.read(file.toString());

        // Assert
        assertThat(result)
            .hasSize(1)
            .containsKey("app.log");

        assertThat(result.get("app.log"))
            .containsExactly("line one", "line two", "line three");
    }

    @Test
    @DisplayName("read должен вернуть содержимое нескольких локальных файлов по glob-паттерну")
    void read_shouldReturnMultipleLocalFiles_whenGlobPattern(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file1 = tempDir.resolve("access.log");
        Path file2 = tempDir.resolve("error.log");
        Files.write(file1, List.of("GET /", "POST /api"));
        Files.write(file2, List.of("NullPointer", "Timeout"));

        String glob = tempDir.resolve("*.log").toString();

        // Act
        Map<String, List<String>> result = service.read(glob);

        // Assert
        assertThat(result)
            .hasSize(2)
            .containsKeys("access.log", "error.log");

        assertThat(result.get("access.log"))
            .containsExactly("GET /", "POST /api");

        assertThat(result.get("error.log"))
            .containsExactly("NullPointer", "Timeout");
    }

    @Test
    @DisplayName("read должен вернуть содержимое удалённого файла")
    void read_shouldReturnRemoteFileContent() throws Exception {
        // Arrange
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/logs/app.log", exchange -> {
            String body = "remote line 1\nremote line 2\n";
            exchange.sendResponseHeaders(200, body.getBytes().length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body.getBytes());
            }
            exchange.close();
        });
        server.start();

        String url = "http://localhost:" + server.getAddress().getPort() + "/logs/app.log";

        // Act
        Map<String, List<String>> result = service.read(url);
        server.stop(0);

        // Assert
        assertThat(result)
            .hasSize(1)
            .containsKey("app.log");

        assertThat(result.get("app.log"))
            .containsExactly("remote line 1", "remote line 2");
    }

    @Test
    @DisplayName("read должен выбросить FileNotFoundException, если локальный файл не существует")
    void read_shouldThrowFileNotFound_whenLocalFileMissing(@TempDir Path tempDir) {
        // Arrange
        Path missing = tempDir.resolve("ghost.log");

        // Act & Assert
        assertThatThrownBy(() -> service.read(missing.toString()))
            .isInstanceOf(FileNotFoundException.class)
            .hasMessageContaining("No files was found");
    }

    @Test
    @DisplayName("read должен выбросить FileNotFoundException, если glob ничего не нашёл")
    void read_shouldThrowFileNotFound_whenGlobMatchesNothing(@TempDir Path tempDir) throws IOException {
        // Arrange
        String glob = tempDir.resolve("*.txt").toString();

        // Act & Assert
        assertThatThrownBy(() -> service.read(glob))
            .isInstanceOf(FileNotFoundException.class)
            .hasMessageContaining("No files was found");
    }

    @Test
    @DisplayName("read должен выбросить IllegalArgumentException при неподдерживаемом расширении")
    void read_shouldThrowIllegalArgument_whenUnsupportedExtension(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("data.json");
        Files.createFile(file);

        // Act & Assert
        assertThatThrownBy(() -> service.read(file.toString()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("read должен выбросить IOException при ошибке HTTP")
    void read_shouldThrowIOException_whenRemoteReturns404() throws Exception {
        // Arrange
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/missing.log", exchange -> {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        server.start();

        String url = "http://localhost:" + server.getAddress().getPort() + "/missing.log";

        // Act & Assert
        assertThatThrownBy(() -> service.read(url))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("Error reading file");

        server.stop(0);
    }

    @Test
    @DisplayName("read должен выбросить IllegalArgumentException при пустом пути")
    void read_shouldThrow_whenEmptyPath() {
        // Act & Assert
        assertThatThrownBy(() -> service.read(""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Error resolving path");
    }

    @Test
    @DisplayName("read должен выбросить IllegalArgumentException при некорректном URL")
    void read_shouldThrow_whenInvalidUrl() {
        // Arrange
        String invalidUrl = "http://";

        // Act & Assert
        assertThatThrownBy(() -> service.read(invalidUrl))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Error resolving path");
    }
}
