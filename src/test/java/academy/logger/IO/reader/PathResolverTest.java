package academy.logger.IO.reader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PathResolverTest {

    private final PathResolver resolver = new PathResolver();

    @Test
    @DisplayName("resolve должен вернуть локальный файл при прямом пути к существующему файлу")
    void resolve_shouldReturnLocalFile_whenDirectPath(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("example.log");
        Files.writeString(file, "test content");

        // Act
        List<ResolvedPath> result = resolver.resolve(file.toString());

        // Assert
        assertThat(result)
            .hasSize(1)
            .first()
            .satisfies(rp -> {
                assertThat(rp.type()).isEqualTo(ResolvedPath.Type.LOCAL);
                assertThat(rp.path()).isEqualTo(file.toString());
            });
    }

    @Test
    @DisplayName("resolve должен вернуть локальные файлы при glob-паттерне")
    void resolve_shouldReturnLocalFiles_whenGlobPattern(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file1 = tempDir.resolve("access.log");
        Path file2 = tempDir.resolve("error.log");
        Files.writeString(file1, "line1");
        Files.writeString(file2, "line2");

        String glob = tempDir.resolve("*.log").toString();

        // Act
        List<ResolvedPath> result = resolver.resolve(glob);

        // Assert
        assertThat(result)
            .hasSize(2)
            .extracting(ResolvedPath::path)
            .containsExactlyInAnyOrder(file1.toString(), file2.toString());
    }

    @Test
    @DisplayName("resolve должен вернуть remote при http/https URL")
    void resolve_shouldReturnRemote_whenHttpOrHttpsUrl() throws IOException {
        // Arrange
        String url = "https://example.com/logs/app.log";

        // Act
        List<ResolvedPath> result = resolver.resolve(url);

        // Assert
        assertThat(result)
            .hasSize(1)
            .first()
            .satisfies(rp -> {
                assertThat(rp.type()).isEqualTo(ResolvedPath.Type.REMOTE);
                assertThat(rp.path()).isEqualTo(url);
            });
    }

    @Test
    @DisplayName("resolve должен бросить исключение при URL с неподдерживаемым расширением")
    void resolve_shouldThrow_whenRemoteUrlHasInvalidExtension() {
        // Arrange
        String url = "https://example.com/data.csv";

        // Act & Assert
        assertThatThrownBy(() -> resolver.resolve(url))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("Unsupported file format");
    }

    @Test
    @DisplayName("resolve должен бросить исключение при локальном пути с неподдерживаемым расширением")
    void resolve_shouldThrow_whenLocalPathHasInvalidExtension(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("data.csv");
        Files.createFile(file);

        // Act & Assert
        assertThatThrownBy(() -> resolver.resolve(file.toString()))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("Unsupported file format");
    }

    @Test
    @DisplayName("resolve должен бросить исключение при glob-паттерне с неподдерживаемым расширением")
    void resolve_shouldThrow_whenGlobContainsInvalidExtension(@TempDir Path tempDir) throws IOException {
        // Arrange
        Files.createFile(tempDir.resolve("report.csv"));
        String glob = tempDir.resolve("*.csv").toString();

        // Act & Assert
        assertThatThrownBy(() -> resolver.resolve(glob))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("Unsupported file format");
    }

    @Test
    @DisplayName("resolve должен обработать прямой путь без glob, даже если он выглядит как паттерн")
    void resolve_shouldTreatAsExactPath_whenNoWildcardButFileExists(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("single.log");
        Files.writeString(file, "content");

        // Act
        List<ResolvedPath> result = resolver.resolve(file.toString());

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().path()).isEqualTo(file.toString());
    }

    @Test
    @DisplayName("resolve должен вернуть пустой список, если glob ничего не нашёл и точного файла нет")
    void resolve_shouldReturnEmptyList_whenGlobMatchesNothingAndExactFileAbsent(@TempDir Path tempDir) throws IOException {
        // Arrange
        String glob = tempDir.resolve("nonexistent*.log").toString();

        // Act
        List<ResolvedPath> result = resolver.resolve(glob);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("resolve должен бросить исключение при недоступной директории в glob")
    void resolve_shouldThrow_whenDirectoryNotAccessible(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path subdir = tempDir.resolve("restricted");
        Files.createDirectory(subdir);
        String glob = subdir.resolve("*.log").toString();
        Files.delete(subdir);

        // Act & Assert
        assertThatThrownBy(() -> resolver.resolve(glob))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("Failed to access directory");
    }

    @Test
    @DisplayName("isRemote должен возвращать false для не-URL строк")
    void isRemote_shouldReturnFalse_forNonUrlStrings(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path logFile = tempDir.resolve("app.log");
        Files.writeString(logFile, "line");

        String localPath = logFile.toString();

        // Act
        List<ResolvedPath> result = resolver.resolve(localPath);

        // Assert
        assertThat(result)
            .isNotEmpty()
            .first()
            .satisfies(rp -> {
                assertThat(rp.type()).isEqualTo(ResolvedPath.Type.LOCAL);
                assertThat(rp.path()).isEqualTo(localPath);
            });
    }
}
