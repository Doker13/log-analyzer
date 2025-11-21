package academy.logger.IO.reader;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileReaderServiceTest {

    private final FileReaderService service = new FileReaderService();


    @Test
    @DisplayName("read должен вернуть строки локального файла")
    void read_shouldReturnLocalFileLines(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("data.log");
        Files.write(file, List.of("a", "b", "c"));

        // Act
        List<String> result = service.read(file.toString());

        // Assert
        assertThat(result).containsExactly("a", "b", "c");
    }


    @Test
    @DisplayName("read должен выбросить исключение если локальный файл не найден")
    void read_shouldThrow_whenLocalFileNotFound(@TempDir Path tempDir) {
        // Arrange
        Path missing = tempDir.resolve("missing.log");

        // Act & Assert
        assertThatThrownBy(() -> service.read(missing.toString()))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("not found");
    }


    @Test
    @DisplayName("read должен выбросить исключение при неподдерживаемом расширении")
    void read_shouldThrow_whenUnsupportedFormat(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("data.json");
        Files.writeString(file, "{}");

        // Act & Assert
        assertThatThrownBy(() -> service.read(file.toString()))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("Unsupported");
    }


    @Test
    @DisplayName("read должен вернуть строки удалённого файла")
    void read_shouldReturnRemoteFileLines() throws Exception {
        // Arrange
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/file.log", exchange -> {
            String body = "x\ny\nz";
            exchange.sendResponseHeaders(200, body.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body.getBytes());
            }
        });
        server.start();

        String url = "http://localhost:" + server.getAddress().getPort() + "/file.log";

        // Act
        List<String> result = service.read(url);
        server.stop(0);

        // Assert
        assertThat(result).containsExactly("x", "y", "z");
    }


    @Test
    @DisplayName("read должен выбросить исключение если удалённый файл вернул 404")
    void read_shouldThrow_whenRemote404() throws Exception {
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
            .hasMessageContaining("404");
        server.stop(0);
    }


    @Test
    @DisplayName("read должен выбросить исключение при пустом пути")
    void read_shouldThrow_whenEmptyPath() {
        // Arrange & Act & Assert
        assertThatThrownBy(() -> service.read(""))
            .isInstanceOf(IOException.class);
    }
}
